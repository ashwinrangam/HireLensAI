package com.hirelens.auth.config;

import com.hirelens.auth.security.JwtAccessDeniedHandler;
import com.hirelens.auth.security.JwtAuthenticationEntryPoint;
import com.hirelens.auth.security.JwtAuthenticationFilter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class AuthSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint authenticationEntryPoint,
            JwtAccessDeniedHandler accessDeniedHandler)
            throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(
                        exceptions ->
                                exceptions
                                        .authenticationEntryPoint(authenticationEntryPoint)
                                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(
                        auth ->
                                auth.requestMatchers(
                                                "/api/auth/**",
                                                "/actuator/health",
                                                "/actuator/health/**",
                                                "/actuator/prometheus",
                                                "/actuator/metrics",
                                                "/actuator/metrics/**",
                                                "/api/v1/health",
                                                "/api/v1/health/**",
                                                "/v3/api-docs/**",
                                                "/swagger-ui/**",
                                                "/swagger-ui.html")
                                        .permitAll()
                                        .requestMatchers("/api/v1/admin/**", "/api/v1/jobs/ingestion/**", "/api/v1/jobs/manual")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/api/v1/employer/**", "/api/employer/**")
                                        .hasAnyRole("EMPLOYER_ADMIN", "RECRUITER", "ADMIN")
                                        .requestMatchers("/api/v1/candidate/**")
                                        .hasAnyRole("CANDIDATE", "ADMIN")
                                        .requestMatchers("/api/candidates/**")
                                        .hasAnyRole("CANDIDATE", "ADMIN")
                                        .requestMatchers(HttpMethod.GET, "/api/matching/jobs/*/explanation")
                                        .hasAnyRole("CANDIDATE", "ADMIN")
                                        .requestMatchers("/api/matching/candidate/**")
                                        .hasAnyRole("CANDIDATE", "ADMIN")
                                        .requestMatchers("/api/matching/jobs/**")
                                        .hasAnyRole("EMPLOYER_ADMIN", "RECRUITER", "ADMIN")
                                        .requestMatchers("/api/matching/score", "/api/matching/explain")
                                        .authenticated()
                                        .requestMatchers("/api/recommendations/jobs")
                                        .hasAnyRole("CANDIDATE", "ADMIN")
                                        .requestMatchers("/api/recommendations/jobs/*/candidates")
                                        .hasAnyRole("EMPLOYER_ADMIN", "RECRUITER", "ADMIN")
                                        .requestMatchers("/api/jobs/**")
                                        .hasAnyRole("CANDIDATE", "ADMIN")
                                        .requestMatchers("/api/employers/**")
                                        .hasAnyRole("EMPLOYER_ADMIN", "RECRUITER", "ADMIN")
                                        .requestMatchers("/api/employer/**")
                                        .hasAnyRole("EMPLOYER_ADMIN", "RECRUITER", "ADMIN")
                                        .requestMatchers("/api/v1/integration/**")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/api/integrations/**")
                                        .hasAnyRole("EMPLOYER_ADMIN", "RECRUITER", "ADMIN")
                                        .requestMatchers(
                                                "/api/v1/auth/**",
                                                "/api/v1/jobs/**",
                                                "/api/v1/search/**",
                                                "/api/v1/ai/**")
                                        .authenticated()
                                        .anyRequest()
                                        .authenticated())
                .addFilterBefore(
                        jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
