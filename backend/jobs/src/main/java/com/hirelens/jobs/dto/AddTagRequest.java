package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.ApplicationTag;
import jakarta.validation.constraints.NotNull;

public record AddTagRequest(@NotNull ApplicationTag tag) {}
