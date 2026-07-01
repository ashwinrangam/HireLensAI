package com.hirelens.candidate.dto;

import com.hirelens.candidate.entity.CandidateProfileStatus;
import com.hirelens.common.validation.ValidationPatterns;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateCandidateProfileRequest(
        @NotBlank(message = "First name is required")
                @Size(max = 128, message = "First name must be at most 128 characters")
                String firstName,
        @NotBlank(message = "Last name is required")
                @Size(max = 128, message = "Last name must be at most 128 characters")
                String lastName,
        @Size(max = 512, message = "Headline must be at most 512 characters") String headline,
        @Size(max = 255, message = "Location must be at most 255 characters") String location,
        List<@Size(max = 128, message = "Each skill must be at most 128 characters") String> skills,
        @Size(max = 10000, message = "Experience summary is too long") String experienceSummary,
        CandidateProfileStatus profileStatus,
        @Email(message = "Contact email must be a valid email address") String contactEmail,
        @Pattern(regexp = ValidationPatterns.PHONE, message = "Phone must be a valid phone number")
                String phone) {}
