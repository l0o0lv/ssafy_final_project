package com.ssafy.pjt.handler;

import com.ssafy.pjt.dto.error.ErrorDto;
import com.ssafy.pjt.exception.CustomException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class CustomExceptionHandler {

    @ExceptionHandler(CustomException.class)
    protected ResponseEntity<ErrorDto> handleCustom400Exception(CustomException exception){
        log.warn("[CustomException] code={}, message={}, detail={}",
                exception.getErrorCode().getCode(), exception.getMessage(), exception.getDetail());
        return ErrorDto.toResponseEntity(exception);
    }

    // 진짜 에러 로그
    @ExceptionHandler(Exception.class)
    protected ResponseEntity<ErrorDto> handleGeneralException(Exception ex) {
        log.error("[Unhandled Exception]", ex); // 전체 스택 출력
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorDto("INTERNAL_SERVER_ERROR", ex.getMessage(),""));
    }
}
