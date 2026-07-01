package com.hirelens.employer.dto;

import com.hirelens.common.validation.ValidationPatterns;
import com.hirelens.employer.entity.CompanySize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CompanyProfileRequest(
        @NotBlank(message = "Company name is required")
                @Size(max = 255, message = "Company name must be at most 255 characters")
                String name,
        @URL(message = "Website must be a valid URL")
                @Size(max = 512, message = "Website must be at most 512 characters")
                String website,
        @Size(max = 128, message = "Industry must be at most 128 characters") String industry,
        CompanySize companySize,
        @Size(max = 255, message = "Location must be at most 255 characters") String location,
        @Size(max = 10000, message = "Description is too long") String description,
        @URL(message = "Logo URL must be a valid URL")
                @Size(max = 1024, message = "Logo URL must be at most 1024 characters")
                String logoUrl,
        @Email(message = "Contact email must be a valid email address") String contactEmail,
        @Pattern(regexp = ValidationPatterns.PHONE, message = "Phone must be a valid phone number")
                String phone) {}
