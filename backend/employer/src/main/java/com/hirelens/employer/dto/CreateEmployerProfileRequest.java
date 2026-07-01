package com.hirelens.employer.dto;

import com.hirelens.common.validation.ValidationPatterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateEmployerProfileRequest(
        @Size(max = 255, message = "Job title must be at most 255 characters") String jobTitle,
        @Size(max = 128, message = "Department must be at most 128 characters") String department,
        @Pattern(regexp = ValidationPatterns.PHONE, message = "Phone must be a valid phone number")
                String phone,
        @NotNull(message = "Company information is required") @Valid
                CompanyProfileRequest company) {}
