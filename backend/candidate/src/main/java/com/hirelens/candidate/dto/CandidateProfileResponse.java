package com.hirelens.candidate.dto;

import com.hirelens.candidate.entity.CandidateProfileStatus;
import com.hirelens.common.dto.AuditMetadataDto;
import java.util.List;

public record CandidateProfileResponse(
        Long id,
        Long userId,
        String email,
        String firstName,
        String lastName,
        String headline,
        String location,
        List<String> skills,
        String experienceSummary,
        CandidateProfileStatus profileStatus,
        String contactEmail,
        String phone,
        boolean active,
        AuditMetadataDto audit) {}
