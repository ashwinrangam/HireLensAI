package com.hirelens.search.matching.dto;

import java.util.List;

public record CandidateJobMatchesResponse(
        List<JobMatchResponse> matches,
        boolean embeddingAvailable,
        String message,
        List<JobMatchResponse> fallbackRecommendations) {

    public static CandidateJobMatchesResponse withMatches(List<JobMatchResponse> matches) {
        return new CandidateJobMatchesResponse(matches, true, null, List.of());
    }
}
