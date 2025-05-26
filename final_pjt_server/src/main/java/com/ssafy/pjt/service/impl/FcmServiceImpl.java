package com.ssafy.pjt.service.impl;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.entity.UserTopicEntity;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.repository.UserTopicRepository;
import com.ssafy.pjt.service.FcmService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Slf4j
@Service
public class FcmServiceImpl implements FcmService {

    private final UserRepository userRepository;
    private final UserTopicRepository userTopicRepository;

    @Autowired
    public FcmServiceImpl(UserRepository userRepository,
                          UserTopicRepository userTopicRepository) {
        this.userRepository = userRepository;
        this.userTopicRepository = userTopicRepository;
    }

    public boolean sendTopic(BookCategory category) {
        String topic = category.name();  // 예: "NOVEL"

        // 다래다래다래다래다래다래다래다래다래다래
        // 다래다래다래다래다래다래다래다래다래다래
        // 다래다래다래다래다래를달래 ㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋ
        Notification notification = Notification.builder()
                .setTitle("새로운 도서 입고 안내 📚")
                .setBody("관심 선택 해놓은 " + category.getKoreanName() + " 분야의 새로운 책이 입고되었습니다. 퉁근이가 확인해보세요!")
                .build();

        Message message = Message.builder()
                .setTopic(topic)
                .setNotification(notification)
                .build();

        try {
            String response = FirebaseMessaging.getInstance().send(message);
            log.info("Successfully sent FCM to topic '{}': {}", topic, response);
            return true;
        } catch (FirebaseMessagingException e) {
            log.error("FCM 전송 실패했지롱", e);
            return false;
        }
    }

    @Override
    public void subscribeTopic(Long userId, BookCategory category) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));
        UserTopicEntity isDuplicated = userTopicRepository.findByUserIdAndCategory(userId, category);

        if(isDuplicated != null){
            throw new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.NOTIFICATION_DUPLICATED_CATEGORY);
        }

        UserTopicEntity userTopicEntity= UserTopicEntity.builder()
                .user(user)
                .category(category)
                .build();

        userTopicRepository.save(userTopicEntity);
    }

    @Override
    public boolean isSubscribe(Long userId, BookCategory category) {
        userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));

        return userTopicRepository.existsByUserIdAndCategory(userId, category);
    }

    @Override
    public void unsubscribe(Long userId, BookCategory category) {
        UserTopicEntity userTopicEntity = userTopicRepository.findByUserIdAndCategory(userId, category);

        userTopicRepository.delete(userTopicEntity);
    }


}
