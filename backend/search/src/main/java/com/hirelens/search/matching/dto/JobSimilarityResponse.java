package com.hirelens.search.matching.dto;

import java.util.List;

public record JobSimilarityResponse(Long candidateId, List<JobMatchResponse> matches) {}
