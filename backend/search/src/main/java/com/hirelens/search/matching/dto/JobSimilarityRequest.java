package com.hirelens.search.matching.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record JobSimilarityRequest(
        @NotEmpty List<Long> jobIds, Long candidateId) {}
