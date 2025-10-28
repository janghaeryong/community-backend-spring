package com.study.common.kongal_back.presentation.dto.auth.response;

import com.study.common.kongal_back.domain.entity.User;
import com.study.common.kongal_back.presentation.dto.auth.info.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
    private UserInfo user;
//    private LocalDateTime createdAt;
//
//    public static RegisterResponse from(User user) {
//        return RegisterResponse.builder()
//                .id(user.getId())
//                .email(user.getEmail())
//                .nickname(user.getNickname())
//                .role(user.getRole().name())
//                .createdAt(user.getCreatedAt())
//                .build();
//    }
}