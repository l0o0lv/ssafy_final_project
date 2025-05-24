package com.ssafy.pjt.entity;

import com.ssafy.pjt.dto.user.UserDto;
import com.ssafy.pjt.dto.user.UserUpdateRequest;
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

    public void updateUser(UserUpdateRequest request){
        if(request.getPassword() != null) this.password = request.getPassword();
        if(request.getName() != null) this.name = request.getName();
        if(request.getAddress() != null) this.address = request.getAddress();
    }
}
