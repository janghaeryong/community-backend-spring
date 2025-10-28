package com.study.common.kongal_back.presentation.dto.auth.response;

import com.study.common.kongal_back.domain.entity.User;
import com.study.common.kongal_back.presentation.dto.auth.info.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private UserInfo user;
}