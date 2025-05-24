package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.UserDto;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.repository.StampRepository;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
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
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없음."));

        int stampQuantity = stampRepository.countByUserId(userId);
        return UserDto.toDto(userEntity, stampQuantity);
    }

    @Override
    public void updateUser(Long userId, UserDto userDto) {
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없음."));

        userEntity.updateUser(userDto);
    }

    @Override
    public void deleteUser(Long userId) {
        UserEntity userEntity = userRepository.findById(userId)
                        .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없음."));

        userRepository.delete(userEntity);
    }
}
