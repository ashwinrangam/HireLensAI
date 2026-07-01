package com.hirelens.search.matching.explanation.dto;

import com.hirelens.search.matching.explanation.MatchExplanationAudience;
import jakarta.validation.constraints.NotNull;

public record ExplainPairRequest(
        @NotNull Long candidateId, @NotNull Long jobId, @NotNull MatchExplanationAudience audience) {}
