package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.AiSummaryStatus;
import java.time.Instant;
import java.util.List;

public record AiSummaryResponse(
        Long applicationId,
        Long candidateId,
        Long jobId,
        int version,
        AiSummaryStatus status,
        int fitScore,
        ScoreBreakdown scoreBreakdown,
        List<StrengthItem> strengths,
        List<GapItem> gaps,
        boolean stale,
        String decisionSupportDisclaimer,
        Instant generatedAt) {}
