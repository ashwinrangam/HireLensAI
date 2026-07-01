package com.hirelens.search.matching.engine.dto;

public record MatchScoreResponse(
        Long candidateId,
        Long jobId,
        int totalScore,
        MatchScoreBreakdown breakdown,
        MatchExplanations explanations) {}
