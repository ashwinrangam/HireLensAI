package com.hirelens.ai.summary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CandidateJobSummaryResponse(
        @Min(0) @Max(100) int fitScore,
        @Min(0) @Max(100) Integer skillsScore,
        @Min(0) @Max(100) Integer experienceScore,
        @Min(0) @Max(100) Integer seniorityScore,
        @Min(0) @Max(100) Integer domainScore,
        @Min(0) @Max(100) Integer locationScore,
        @Valid @NotNull List<SummaryStrengthItem> strengths,
        @Valid @NotNull List<SummaryGapItem> gaps) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SummaryStrengthItem(
            @NotBlank String category,
            @NotBlank String title,
            @NotBlank String explanation) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SummaryGapItem(
            @NotBlank String category,
            @NotBlank String title,
            @NotBlank String explanation) {}
}
