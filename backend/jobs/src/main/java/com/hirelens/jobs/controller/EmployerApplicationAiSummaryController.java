package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.dto.AiSummaryResponse;
import com.hirelens.jobs.service.ApplicationAiSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer/applications/{applicationId}/ai-summary")
@Tag(name = "Application AI Summary", description = "AI-generated candidate summaries for applications")
@SecurityRequirement(name = "bearerAuth")
public class EmployerApplicationAiSummaryController {

    private final ApplicationAiSummaryService applicationAiSummaryService;

    public EmployerApplicationAiSummaryController(
            ApplicationAiSummaryService applicationAiSummaryService) {
        this.applicationAiSummaryService = applicationAiSummaryService;
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Generate an AI summary for an application")
    public ApiResponse<AiSummaryResponse> generate(@PathVariable Long applicationId) {
        return ApiResponse.ok(
                "AI summary generated", applicationAiSummaryService.generate(applicationId));
    }

    @GetMapping
    @Operation(summary = "Get the latest AI summary for an application")
    public ApiResponse<AiSummaryResponse> get(@PathVariable Long applicationId) {
        return ApiResponse.ok(applicationAiSummaryService.get(applicationId));
    }

    @PostMapping("/regenerate")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Force regeneration of the AI summary")
    public ApiResponse<AiSummaryResponse> regenerate(@PathVariable Long applicationId) {
        return ApiResponse.ok(
                "AI summary regenerated", applicationAiSummaryService.regenerate(applicationId));
    }
}
