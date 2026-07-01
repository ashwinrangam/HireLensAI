package com.hirelens.auth.service;

import com.hirelens.auth.dto.AuthResponse;
import com.hirelens.auth.dto.ForgotPasswordRequest;
import com.hirelens.auth.dto.LoginRequest;
import com.hirelens.auth.dto.MessageResponse;
import com.hirelens.auth.dto.RefreshTokenRequest;
import com.hirelens.auth.dto.SignupRequest;
import com.hirelens.auth.dto.UserSummary;
import com.hirelens.auth.entity.RefreshToken;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.UnauthorizedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid email or password";
    private static final String FORGOT_PASSWORD_MESSAGE =
            "If an account exists for this email, password reset instructions will be sent.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        validateSignupRole(request.role());

        String normalizedEmail = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException("Email is already registered");
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setEnabled(true);

        User savedUser = userRepository.save(user);
        return issueTokens(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user =
                userRepository
                        .findByEmailIgnoreCase(normalizeEmail(request.email()))
                        .filter(User::isEnabled)
                        .filter(
                                u ->
                                        passwordEncoder.matches(
                                                request.password(), u.getPasswordHash()))
                        .orElseThrow(() -> new UnauthorizedException(INVALID_CREDENTIALS));

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken =
                refreshTokenService.validateRefreshToken(request.refreshToken());
        User user = refreshToken.getUser();
        return issueTokens(user);
    }

    @Transactional
    public MessageResponse logout(RefreshTokenRequest request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
        return new MessageResponse("Logged out successfully");
    }

    @Transactional(readOnly = true)
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()));
        return new MessageResponse(FORGOT_PASSWORD_MESSAGE);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        UserSummary summary = new UserSummary(user.getId(), user.getEmail(), user.getRole());
        return AuthResponse.of(
                accessToken,
                refreshToken.getToken(),
                jwtService.accessTokenExpiresInSeconds(),
                summary);
    }

    private void validateSignupRole(Role role) {
        if (role == Role.ADMIN || role == Role.RECRUITER) {
            throw new BusinessException("Role is not allowed for self-registration");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
