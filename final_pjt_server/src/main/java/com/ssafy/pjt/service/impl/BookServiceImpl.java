package com.ssafy.pjt.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.pjt.dto.kakao.BookDocument;
import com.ssafy.pjt.dto.book.BookDetailResponse;
import com.ssafy.pjt.dto.book.BookResponse;
import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.BookLikeRepository;
import com.ssafy.pjt.repository.BookRepository;
import com.ssafy.pjt.repository.ReviewRepository;
import com.ssafy.pjt.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookLikeRepository bookLikeRepository;
    private final ReviewRepository reviewRepository;

    @Autowired
    public BookServiceImpl(BookRepository bookRepository,
                           ReviewRepository reviewRepository,
                           BookLikeRepository bookLikeRepository) {
        this.bookRepository = bookRepository;
        this.reviewRepository = reviewRepository;
        this.bookLikeRepository = bookLikeRepository;
    }

    @Override
    public List<BookResponse> readAllBooksByCategoryAndSort(BookCategory category, BookSort sort) {
        List<BookEntity> books;

        switch (sort) {
            case LATEST -> books = bookRepository.findByCategoryOrderByPublishedDateDesc(category);
            case PRICE_LOW -> books = bookRepository.findByCategoryOrderBySalePriceAsc(category);
            case PRICE_HIGH -> books = bookRepository.findByCategoryOrderBySalePriceDesc(category);
            case POPULAR -> {
                books = bookRepository.findByCategory(category);
                return books.stream()
                        .map(book -> {
                            double avg = reviewRepository.findAverageRatingByBookId(book.getId());
                            double roundedAvg = Math.round(avg * 10.0) / 10.0;
                            return BookResponse.toDto(book, roundedAvg);
                        })
                        .sorted((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()))
                        .toList();
            }
            default -> throw new IllegalArgumentException("정렬 조건이 유효하지 않습니다.");
        }

        return books.stream()
                .map(book -> {
                    double avg = reviewRepository.findAverageRatingByBookId(book.getId());
                    return BookResponse.toDto(book, avg);
                })
                .toList();
    }

    @Override
    public BookDetailResponse readBookById(Long bookId, Long userId ) {
        BookEntity book = bookRepository.findById(bookId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.BOOK_NOT_FOUND));

        boolean isLike = bookLikeRepository.existsByUserIdAndBookId(bookId,userId);
        double avg = reviewRepository.findAverageRatingByBookId(bookId);
        double roundedAvg = Math.round(avg * 10.0) / 10.0;
        return BookDetailResponse.toDto(book, roundedAvg, isLike);
    }

    @Override
    public BookDetailResponse recommendBook(Long userId) {
        long count = bookRepository.countBooks();
        int offset = new Random().nextInt((int) count);
        Page<BookEntity> page = bookRepository.findWithPage(PageRequest.of(offset, 1));
        BookEntity book = page.getContent().get(0);
        boolean isLike = bookLikeRepository.existsByUserIdAndBookId(book.getId(),userId);
        double avg = reviewRepository.findAverageRatingByBookId(book.getId());
        double roundedAvg = Math.round(avg * 10.0) / 10.0;
        return BookDetailResponse.toDto(book, roundedAvg, isLike);

    }

    @Override
    public List<BookResponse> bestSeller() {
        List<BookEntity> books = bookRepository.findAll(); // 모든 책 조회

        return books.stream()
                .map(book -> {
                    double avg = reviewRepository.findAverageRatingByBookId(book.getId());
                    return BookResponse.toDto(book, avg);
                })
                .sorted((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating())) // 내림차순 정렬
                .limit(10)
                .toList();
    }

    @Override
    public List<BookResponse> searchBookByKeyword(String keyword) {
        String normalized = keyword.replaceAll("\\s+", ""); // 검색어 공백 제거

        List<BookEntity> byTitle = bookRepository.findByTitleIgnoringSpace(normalized);
        List<BookEntity> byAuthor = bookRepository.findByAuthorIgnoringSpace(normalized);

        Set<BookEntity> merged = new HashSet<>();
        merged.addAll(byTitle);
        merged.addAll(byAuthor);

        return merged.stream()
                .map(book -> {
                    double avgRating = reviewRepository.findAverageRatingByBookId(book.getId());
                    return BookResponse.toDto(book, avgRating);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void searchAndSave(String query) throws JsonProcessingException {
        final String API_KEY = "c1af57d95dbdd7ffac7b269e851140f9";
        String url = "https://dapi.kakao.com/v3/search/book?target=title&query=" + query;

        // 1. 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + API_KEY);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        // 2. RestTemplate exchange() 사용
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
        );

        System.out.println(response.getBody());
        // 3. JSON 파싱
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.getBody()).get("documents");

        for (JsonNode node : root) {
            BookDocument book = new BookDocument();
            book.setTitle(node.get("title").asText());
            book.setAuthors(
                    node.get("authors").isArray() ?
                            String.join(", ",
                                    mapper.convertValue(node.get("authors"), List.class)) : ""
            );
            book.setContents(node.get("contents").asText());
            book.setPublisher(node.get("publisher").asText());
            book.setDatetime(node.get("datetime").asText());
            book.setIsbn(node.get("isbn").asText());
            book.setPrice(node.get("price").asInt());
            book.setSale_price(node.get("sale_price").asInt());
            book.setStatus(node.get("status").asText());
            book.setThumbnail(node.get("thumbnail").asText());

                BookEntity entityToSave = BookDocument.toEntity(book, BookCategory.COMPUTER_IT.name());
                bookRepository.save(entityToSave);
        }
    }
}
