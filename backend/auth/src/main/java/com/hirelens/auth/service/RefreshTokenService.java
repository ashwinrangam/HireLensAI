package com.hirelens.auth.service;

import com.hirelens.auth.config.JwtProperties;
import com.hirelens.auth.entity.RefreshToken;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.RefreshTokenRepository;
import com.hirelens.common.exception.UnauthorizedException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString().replace("-", ""));
        refreshToken.setExpiryDate(Instant.now().plus(jwtProperties.getRefreshTokenExpiry()));
        refreshToken.setRevoked(false);
        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional(readOnly = true)
    public RefreshToken validateRefreshToken(String tokenValue) {
        RefreshToken refreshToken =
                refreshTokenRepository
                        .findByToken(tokenValue)
                        .orElseThrow(
                                () ->
                                        new UnauthorizedException(
                                                "Invalid or expired refresh token"));

        if (!refreshToken.isActive()) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        if (!refreshToken.getUser().isEnabled()) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeRefreshToken(String tokenValue) {
        refreshTokenRepository
                .findByToken(tokenValue)
                .ifPresent(
                        token -> {
                            token.setRevoked(true);
                            refreshTokenRepository.save(token);
                        });
    }
}
