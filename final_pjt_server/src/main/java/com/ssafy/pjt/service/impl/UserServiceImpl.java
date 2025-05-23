package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.UserDto;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    //TODO: 스탬프 개수와 같이 반환하는 로직 필요
    @Override
    public UserDto readUserByUserId(String userId) {
        UserEntity userEntity = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없음."));

        return UserDto.toDto(userEntity);
    }

    @Override
    public void updateUser(String userId, UserDto userDto) {
        UserEntity userEntity = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없음."));

        userEntity.updateUser(userDto);
    }

    @Override
    public void deleteUser(String userId) {
        UserEntity userEntity = userRepository.findById(Long.valueOf(userId))
                        .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없음."));

        userRepository.delete(userEntity);
    }
}
