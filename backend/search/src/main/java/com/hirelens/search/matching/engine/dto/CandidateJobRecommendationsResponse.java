package com.hirelens.search.matching.engine.dto;

import com.hirelens.common.model.PagedResponse;
import com.hirelens.search.matching.JobMatchFilter;

public record CandidateJobRecommendationsResponse(
        PagedResponse<RankedJobMatchItem> recommendations, JobMatchFilter appliedFilters) {}
