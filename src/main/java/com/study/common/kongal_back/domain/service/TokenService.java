package com.study.common.kongal_back.domain.service;

import com.study.common.kongal_back.domain.entity.User;

public interface TokenService {
    String generateAccessToken(User user);
    String generateRefreshToken();
    String hashToken(String token);
    boolean validateToken(String token);
    Long getUserIdFromToken(String token);
}