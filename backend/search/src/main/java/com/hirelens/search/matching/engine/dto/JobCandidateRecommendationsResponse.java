package com.hirelens.search.matching.engine.dto;

import com.hirelens.common.model.PagedResponse;

public record JobCandidateRecommendationsResponse(
        Long jobId, PagedResponse<RankedCandidateMatchItem> recommendations) {}
