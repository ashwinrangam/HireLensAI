package com.hirelens.auth.service;

import com.hirelens.auth.config.JwtProperties;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.common.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_ROLE = "role";

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.secretKey =
                Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtProperties.getAccessTokenExpiry());

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(CLAIM_USER_ID, user.getId())
                .claim(CLAIM_EMAIL, user.getEmail())
                .claim(CLAIM_ROLE, user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(secretKey)
                .compact();
    }

    public long accessTokenExpiresInSeconds() {
        return jwtProperties.getAccessTokenExpiry().toSeconds();
    }

    public JwtUserClaims parseAccessToken(String token) {
        try {
            Claims claims =
                    Jwts.parser()
                            .verifyWith(secretKey)
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();

            Long userId = claims.get(CLAIM_USER_ID, Long.class);
            String email = claims.get(CLAIM_EMAIL, String.class);
            String roleValue = claims.get(CLAIM_ROLE, String.class);

            if (userId == null || email == null || roleValue == null) {
                throw new UnauthorizedException("Invalid access token");
            }

            return new JwtUserClaims(userId, email, Role.valueOf(roleValue));
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid or expired access token");
        }
    }

    public record JwtUserClaims(Long userId, String email, Role role) {}
}
