package com.ssafy.pjt.entity;

import com.ssafy.pjt.dto.UserDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter @Builder
@Table(name = "user")
@NoArgsConstructor @AllArgsConstructor
public class UserEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    private String email;
    private String password;
    private String name;
    private String phoneNum;
    private String address;

    public void updateUser(UserDto userDto){
        if(userDto.getPassword() != null) this.password = userDto.getPassword();
        if(userDto.getName() != null) this.name = userDto.getName();
        if(userDto.getAddress() != null) this.address = userDto.getAddress();
    }
}
