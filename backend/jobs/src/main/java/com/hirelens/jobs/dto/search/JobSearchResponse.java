package com.hirelens.jobs.dto.search;

import java.util.List;

public record JobSearchResponse(
        List<JobSearchResultItem> results,
        int page,
        int size,
        long totalElements,
        int totalPages) {}
