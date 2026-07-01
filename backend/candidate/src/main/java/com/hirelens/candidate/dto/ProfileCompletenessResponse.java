package com.hirelens.candidate.dto;

import java.util.List;

public record ProfileCompletenessResponse(
        int totalPercentage,
        List<ProfileCompletenessSectionResponse> sections,
        List<String> missingSections) {}
