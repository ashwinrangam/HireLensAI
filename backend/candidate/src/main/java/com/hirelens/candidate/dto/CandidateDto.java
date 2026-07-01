package com.hirelens.candidate.dto;

import com.hirelens.candidate.entity.CandidateProfileStatus;
import java.util.List;

/** Placeholder DTO for candidate profile responses. */
public record CandidateDto(
        Long id,
        Long userId,
        String firstName,
        String lastName,
        String headline,
        String location,
        List<String> skills,
        String experienceSummary,
        CandidateProfileStatus profileStatus) {}
