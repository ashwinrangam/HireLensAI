package com.hirelens.search.matching.engine.dto;

import jakarta.validation.constraints.NotNull;

public record ScorePairRequest(@NotNull Long candidateId, @NotNull Long jobId) {}
