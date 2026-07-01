package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.PipelineStage;
import java.time.Instant;

public record ApplicationStageResponse(
        Long applicationId,
        PipelineStage previousStage,
        PipelineStage stage,
        Instant changedAt,
        Long changedByUserId) {}
