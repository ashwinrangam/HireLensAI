package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.PipelineStage;
import java.time.Instant;

public record StageChangeResponse(
        Long applicationId, PipelineStage previousStage, PipelineStage newStage, Instant changedAt) {}
