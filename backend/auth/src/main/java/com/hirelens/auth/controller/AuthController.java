package com.hirelens.auth.controller;

import com.hirelens.auth.dto.AuthResponse;
import com.hirelens.auth.dto.ForgotPasswordRequest;
import com.hirelens.auth.dto.LoginRequest;
import com.hirelens.auth.dto.MessageResponse;
import com.hirelens.auth.dto.RefreshTokenRequest;
import com.hirelens.auth.dto.SignupRequest;
import com.hirelens.auth.service.AuthService;
import com.hirelens.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Signup, login, token refresh, and password reset APIs")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new platform user")
    public ApiResponse<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok("Registration successful", authService.signup(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and issue JWT tokens")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Exchange a valid refresh token for a new access token")
    public ApiResponse<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout user and revoke refresh token")
    public ApiResponse<MessageResponse> logout(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.logout(request));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Start password reset flow (placeholder)")
    public ApiResponse<MessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        return ApiResponse.ok(authService.forgotPassword(request));
    }
}
