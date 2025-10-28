package com.study.common.kongal_back.domain.usecase;

import com.study.common.kongal_back.domain.entity.User;

public interface AuthUseCase {
    User registerUser(String email, String password, String nickname);
    TokenPair loginUser(String email, String password);
    TokenPair refreshTokens(String refreshToken);
    void logoutUser(String refreshToken);
    
    record TokenPair(String accessToken, String refreshToken) {}
}