package com.hirelens.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EnrichmentExtractionResponse(
        @Valid @NotNull List<ExtractedSkillDto> skills,
        @Valid @NotNull List<ExtractedExperienceDto> experiences,
        @Valid @NotNull List<ExtractedTitleDto> titles,
        @Valid @NotNull List<ExtractedDomainDto> domains,
        @Valid ExtractedSeniorityDto seniority) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ExtractedSkillDto(
            @NotBlank String name,
            @NotBlank String type,
            @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal confidence) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ExtractedExperienceDto(
            String company,
            String title,
            String startDate,
            String endDate,
            String summary,
            List<String> unclearFields) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ExtractedTitleDto(@NotBlank String title, String roleCategory, boolean current) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ExtractedDomainDto(
            @NotBlank String domain, @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal confidence) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ExtractedSeniorityDto(
            @NotBlank String level, @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal confidence) {}
}
