package com.hirelens.search.recommendation.dto;

import java.util.List;

public record CandidateRecommendationItem(
        Long candidateId,
        String name,
        String headline,
        int fitScore,
        String explanationSummary,
        List<String> strengths,
        List<String> missingSkills) {}
