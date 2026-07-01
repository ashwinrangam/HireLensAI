package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.PipelineStage;
import jakarta.validation.constraints.NotNull;

public record UpdateStageRequest(@NotNull PipelineStage stage) {}
