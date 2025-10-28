package com.study.common.kongal_back.domain.repository;

import com.study.common.kongal_back.domain.entity.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken refreshToken);
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    void deleteByUserId(Long userId);
    void deleteByTokenHash(String tokenHash);
    void deleteExpiredTokens();
}