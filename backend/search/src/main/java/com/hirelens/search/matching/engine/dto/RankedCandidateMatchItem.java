package com.hirelens.search.matching.engine.dto;

public record RankedCandidateMatchItem(
        CandidateMatchSummary candidate,
        int totalScore,
        MatchScoreBreakdown breakdown,
        MatchExplanations explanations) {}
