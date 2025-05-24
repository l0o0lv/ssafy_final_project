package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.UserDto;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.StampRepository;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final StampRepository stampRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           StampRepository stampRepository) {
        this.userRepository = userRepository;
        this.stampRepository = stampRepository;
    }

    @Override
    public UserDto readUserByUserId(Long userId) {
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));

        int stampQuantity = stampRepository.sumStampQuantityByUserId(userId);
        return UserDto.toDto(userEntity, stampQuantity);
    }

    @Override
    public void updateUser(Long userId, UserDto userDto) {
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));

        userEntity.updateUser(userDto);
    }

    @Override
    public void deleteUser(Long userId) {
        UserEntity userEntity = userRepository.findById(userId)
                        .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));

        userRepository.delete(userEntity);
    }
}
