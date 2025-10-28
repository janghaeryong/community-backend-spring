package com.study.common.kongal_back.presentation.controller;

import com.study.common.kongal_back.domain.entity.User;
import com.study.common.kongal_back.presentation.dto.auth.request.*;
import com.study.common.kongal_back.presentation.dto.auth.response.*;
import com.study.common.kongal_back.presentation.dto.auth.info.UserInfo;
import com.study.common.kongal_back.presentation.dto.common.ApiResponse;
import com.study.common.kongal_back.domain.usecase.AuthUseCase;
import com.study.common.kongal_back.domain.usecase.AuthUseCaseImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication API")
public class AuthController {
    
    private final AuthUseCase authUseCase;
    
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Register a new user with email, password, and nickname")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        User user = authUseCase.registerUser(request.getEmail(), request.getPassword(), request.getNickname());
        RegisterResponse response = RegisterResponse.builder()
                .user(UserInfo.from(user))
                .build();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Login with email and password to get access and refresh tokens")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthUseCase.TokenPair tokens = authUseCase.loginUser(request.getEmail(), request.getPassword());
        
        User user = ((AuthUseCaseImpl) authUseCase).getUserByEmail(request.getEmail());
        LoginResponse response = LoginResponse.builder()
                .accessToken(tokens.accessToken())
                .refreshToken(tokens.refreshToken())
                .user(UserInfo.from(user))
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Refresh tokens", description = "Get new access and refresh tokens using refresh token")
    public ResponseEntity<ApiResponse<TokenRefreshResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        AuthUseCase.TokenPair tokens = authUseCase.refreshTokens(request.getRefreshToken());
        TokenRefreshResponse response = TokenRefreshResponse.builder()
                .accessToken(tokens.accessToken())
                .refreshToken(tokens.refreshToken())
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Logout user", description = "Logout user and revoke refresh token")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {
        authUseCase.logoutUser(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
    
    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Get current authenticated user information")
    public ResponseEntity<ApiResponse<UserInfo>> getCurrentUser(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // 토큰에서 사용자 ID 추출
            Long userId = ((AuthUseCaseImpl) authUseCase).getUserIdFromToken(token);
            
            // 사용자 정보 조회
            User user = ((AuthUseCaseImpl) authUseCase).getUserById(userId);
            UserInfo userInfo = UserInfo.from(user);
            
            return ResponseEntity.ok(ApiResponse.success(userInfo));
        } catch (Exception e) {
            return ResponseEntity.status(401)
                .body(ApiResponse.error(401, "Invalid or expired token"));
        }
    }
}