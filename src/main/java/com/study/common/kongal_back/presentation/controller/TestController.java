package com.study.common.kongal_back.presentation.controller;

import com.study.common.kongal_back.domain.entity.User;
import com.study.common.kongal_back.presentation.dto.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@Tag(name = "Test", description = "Test API for authentication")
public class TestController {
    
    @GetMapping("/public")
    @Operation(summary = "Public endpoint", description = "Test endpoint that doesn't require authentication")
    public ResponseEntity<ApiResponse<String>> publicEndpoint() {
        return ResponseEntity.ok(ApiResponse.success("This is a public endpoint"));
    }
    
    @GetMapping("/protected")
    @Operation(
            summary = "Protected endpoint", 
            description = "Test endpoint that requires authentication",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<ApiResponse<String>> protectedEndpoint(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Hello " + user.getNickname() + "! This is a protected endpoint"));
    }
}