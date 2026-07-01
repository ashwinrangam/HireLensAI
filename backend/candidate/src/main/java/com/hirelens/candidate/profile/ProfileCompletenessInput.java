package com.hirelens.candidate.profile;

import java.util.List;

public record ProfileCompletenessInput(
        String headline,
        String location,
        String phone,
        String contactEmail,
        String experienceSummary,
        List<String> skills,
        boolean hasParsedResume,
        String resumeText,
        boolean hasEnrichmentSkills,
        boolean hasEnrichmentExperience,
        boolean enrichmentReviewed) {}
