package com.hirelens.jobs.dto.search;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobSemanticSearchRequest(
        @NotBlank @Size(max = 2000) String query,
        JobSearchFilters filters,
        Integer page,
        Integer size,
        JobSearchSort sort) {}
