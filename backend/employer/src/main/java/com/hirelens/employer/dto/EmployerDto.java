package com.hirelens.employer.dto;

import com.hirelens.employer.entity.EmployerAccountStatus;

/** Placeholder DTO for employer profile responses. */
public record EmployerDto(
        Long id,
        Long userId,
        Long companyId,
        String jobTitle,
        String department,
        EmployerAccountStatus accountStatus) {}
