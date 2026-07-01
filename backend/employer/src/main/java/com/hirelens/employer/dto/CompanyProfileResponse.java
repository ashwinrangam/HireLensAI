package com.hirelens.employer.dto;

import com.hirelens.common.dto.AuditMetadataDto;
import com.hirelens.employer.entity.CompanySize;

public record CompanyProfileResponse(
        Long id,
        String name,
        String website,
        String industry,
        CompanySize companySize,
        String location,
        String description,
        String logoUrl,
        String contactEmail,
        String phone,
        AuditMetadataDto audit) {}
