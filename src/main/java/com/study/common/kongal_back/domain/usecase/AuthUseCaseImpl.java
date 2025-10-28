package com.study.common.kongal_back.domain.usecase;

import com.study.common.kongal_back.domain.entity.RefreshToken;
import com.study.common.kongal_back.domain.entity.User;
import com.study.common.kongal_back.domain.repository.RefreshTokenRepository;
import com.study.common.kongal_back.domain.repository.UserRepository;
import com.study.common.kongal_back.domain.service.PasswordService;
import com.study.common.kongal_back.domain.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Transactional
public class AuthUseCaseImpl implements AuthUseCase {
    
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordService passwordService;
    private final TokenService tokenService;
    
    @Override
    public User registerUser(String email, String password, String nickname) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        User user = User.builder()
                .email(email)
                .password(passwordService.encode(password))
                .nickname(nickname)
                .role(User.Role.USER)
                .build();
        
        return userRepository.save(user);
    }
    
    @Override
    public TokenPair loginUser(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        
        if (!passwordService.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        
        refreshTokenRepository.deleteByUserId(user.getId());
        
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken();
        
        saveRefreshToken(user.getId(), refreshToken);
        
        return new TokenPair(accessToken, refreshToken);
    }
    
    @Override
    public TokenPair refreshTokens(String refreshToken) {
        String tokenHash = tokenService.hashToken(refreshToken);
        
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        
        if (!storedToken.isValid()) {
            refreshTokenRepository.deleteByTokenHash(tokenHash);
            throw new IllegalArgumentException("Invalid refresh token");
        }
        
        User user = userRepository.findById(storedToken.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        refreshTokenRepository.deleteByTokenHash(tokenHash);
        
        String newAccessToken = tokenService.generateAccessToken(user);
        String newRefreshToken = tokenService.generateRefreshToken();
        
        saveRefreshToken(user.getId(), newRefreshToken);
        
        return new TokenPair(newAccessToken, newRefreshToken);
    }
    
    @Override
    public void logoutUser(String refreshToken) {
        String tokenHash = tokenService.hashToken(refreshToken);
        refreshTokenRepository.deleteByTokenHash(tokenHash);
    }
    
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
    
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
    
    public Long getUserIdFromToken(String token) {
        if (!tokenService.validateToken(token)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        return tokenService.getUserIdFromToken(token);
    }
    
    private void saveRefreshToken(Long userId, String refreshToken) {
        String tokenHash = tokenService.hashToken(refreshToken);
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(7);
        
        RefreshToken token = RefreshToken.builder()
                .userId(userId)
                .tokenHash(tokenHash)
                .expiresAt(expiresAt)
                .build();
        
        refreshTokenRepository.save(token);
    }
}