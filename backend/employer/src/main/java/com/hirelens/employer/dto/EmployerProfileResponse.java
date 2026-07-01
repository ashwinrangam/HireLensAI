package com.hirelens.employer.dto;

import com.hirelens.common.dto.AuditMetadataDto;
import com.hirelens.employer.entity.EmployerAccountStatus;

public record EmployerProfileResponse(
        Long id,
        Long userId,
        String email,
        String jobTitle,
        String department,
        String phone,
        EmployerAccountStatus accountStatus,
        boolean active,
        CompanyProfileResponse company,
        AuditMetadataDto audit) {}
