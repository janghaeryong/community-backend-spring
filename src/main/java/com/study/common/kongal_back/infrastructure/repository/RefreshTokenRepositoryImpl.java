package com.study.common.kongal_back.infrastructure.repository;

import com.study.common.kongal_back.domain.entity.RefreshToken;
import com.study.common.kongal_back.domain.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {
    
    private final JpaRefreshTokenRepository jpaRefreshTokenRepository;
    
    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return jpaRefreshTokenRepository.save(refreshToken);
    }
    
    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jpaRefreshTokenRepository.findByTokenHash(tokenHash);
    }
    
    @Override
    public void deleteByUserId(Long userId) {
        jpaRefreshTokenRepository.deleteByUserId(userId);
    }
    
    @Override
    public void deleteByTokenHash(String tokenHash) {
        jpaRefreshTokenRepository.deleteByTokenHash(tokenHash);
    }
    
    @Override
    public void deleteExpiredTokens() {
        jpaRefreshTokenRepository.deleteExpiredTokens(LocalDateTime.now());
    }
}