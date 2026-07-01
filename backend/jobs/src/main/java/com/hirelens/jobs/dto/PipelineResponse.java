package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.PipelineStage;
import java.util.List;

public record PipelineResponse(List<PipelineStageGroup> stages) {}
