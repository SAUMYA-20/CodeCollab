package com.codecollab.auth.controller;

import com.codecollab.auth.dto.AuthResponse;
import com.codecollab.auth.dto.LoginRequest;
import com.codecollab.auth.dto.RefreshTokenRequest;
import com.codecollab.auth.dto.SignupRequest;
import com.codecollab.auth.service.AuthService;
import com.codecollab.common.dto.ApiResponse;
import com.codecollab.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    @Operation(summary = "Register a new user")
    public ApiResponse<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok("Registration successful", authService.signup(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and revoke refresh tokens")
    public ApiResponse<Void> logout() {
        authService.logout(SecurityUtils.getCurrentUserId());
        return ApiResponse.ok("Logged out", null);
    }
}
