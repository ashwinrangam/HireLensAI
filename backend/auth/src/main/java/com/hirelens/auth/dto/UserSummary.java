package com.hirelens.auth.dto;

import com.hirelens.auth.entity.Role;

public record UserSummary(Long id, String email, Role role) {}
