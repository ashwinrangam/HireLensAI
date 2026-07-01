package com.hirelens.employer.dto;

import com.hirelens.employer.entity.CompanySize;

/** Placeholder DTO for company profile responses. */
public record CompanyDto(
        Long id,
        String name,
        String website,
        String industry,
        CompanySize companySize,
        String location,
        String description,
        String logoUrl) {}
