package com.hirelens.search.matching.engine.dto;

import com.hirelens.jobs.dto.JobResponse;

public record RankedJobMatchItem(
        JobResponse job,
        int totalScore,
        MatchScoreBreakdown breakdown,
        MatchExplanations explanations) {}
