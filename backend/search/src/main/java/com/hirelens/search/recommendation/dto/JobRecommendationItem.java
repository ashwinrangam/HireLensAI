package com.hirelens.search.recommendation.dto;

public record JobRecommendationItem(
        Long jobId,
        String title,
        String company,
        String location,
        int matchScore,
        String explanationSummary,
        CompactScoreBreakdown scoreBreakdown) {}
