package com.hirelens.common.profile;

public record ProfileCompletenessEnrichmentSnapshot(
        boolean hasEnrichmentSkills,
        boolean hasEnrichmentExperience,
        boolean enrichmentReviewed) {}
