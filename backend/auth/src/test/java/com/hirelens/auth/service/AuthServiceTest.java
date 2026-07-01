package com.hirelens.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hirelens.auth.config.JwtProperties;
import com.hirelens.auth.dto.AuthResponse;
import com.hirelens.auth.dto.LoginRequest;
import com.hirelens.auth.dto.RefreshTokenRequest;
import com.hirelens.auth.dto.SignupRequest;
import com.hirelens.auth.entity.RefreshToken;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.UnauthorizedException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenService refreshTokenService;

    private AuthService authService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setSecret("test-secret-key-minimum-256-bits-for-hmac-sha256-algorithms!!");
        jwtProperties.setAccessTokenExpiry(Duration.ofMinutes(15));
        jwtProperties.setRefreshTokenExpiry(Duration.ofDays(7));

        JwtService jwtService = new JwtService(jwtProperties);
        authService =
                new AuthService(userRepository, passwordEncoder, jwtService, refreshTokenService);
    }

    @Test
    void signupCreatesUserAndReturnsTokens() {
        SignupRequest request =
                new SignupRequest("user@hirelens.dev", "password123", Role.CANDIDATE);
        when(userRepository.existsByEmailIgnoreCase("user@hirelens.dev")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(
                        invocation -> {
                            User user = invocation.getArgument(0);
                            user.setId(1L);
                            return user;
                        });

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-token-value");
        when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(refreshToken);

        AuthResponse response = authService.signup(request);

        assertNotNull(response.accessToken());
        assertEquals("refresh-token-value", response.refreshToken());
        assertEquals(Role.CANDIDATE, response.user().role());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void signupRejectsAdminSelfRegistration() {
        SignupRequest request = new SignupRequest("admin@hirelens.dev", "password123", Role.ADMIN);

        assertThrows(BusinessException.class, () -> authService.signup(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginReturnsGenericErrorForInvalidCredentials() {
        LoginRequest request = new LoginRequest("missing@hirelens.dev", "password123");
        when(userRepository.findByEmailIgnoreCase("missing@hirelens.dev"))
                .thenReturn(Optional.empty());

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, () -> authService.login(request));

        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void loginReturnsTokensForValidCredentials() {
        User user = new User();
        user.setId(10L);
        user.setEmail("user@hirelens.dev");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(Role.EMPLOYER_ADMIN);
        user.setEnabled(true);

        when(userRepository.findByEmailIgnoreCase("user@hirelens.dev"))
                .thenReturn(Optional.of(user));

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-token");
        when(refreshTokenService.createRefreshToken(user)).thenReturn(refreshToken);

        AuthResponse response =
                authService.login(new LoginRequest("user@hirelens.dev", "password123"));

        assertNotNull(response.accessToken());
        assertEquals(Role.EMPLOYER_ADMIN, response.user().role());
    }

    @Test
    void refreshTokenRejectsInvalidToken() {
        when(refreshTokenService.validateRefreshToken("bad-token"))
                .thenThrow(new UnauthorizedException("Invalid or expired refresh token"));

        assertThrows(
                UnauthorizedException.class,
                () -> authService.refreshToken(new RefreshTokenRequest("bad-token")));
    }

    @Test
    void refreshTokenReturnsNewAccessToken() {
        User user = new User();
        user.setId(5L);
        user.setEmail("user@hirelens.dev");
        user.setRole(Role.CANDIDATE);
        user.setEnabled(true);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("valid-refresh");
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600));
        refreshToken.setRevoked(false);

        when(refreshTokenService.validateRefreshToken("valid-refresh")).thenReturn(refreshToken);
        when(refreshTokenService.createRefreshToken(user)).thenReturn(refreshToken);

        AuthResponse response = authService.refreshToken(new RefreshTokenRequest("valid-refresh"));

        assertNotNull(response.accessToken());
        assertEquals(Role.CANDIDATE, response.user().role());
    }
}
