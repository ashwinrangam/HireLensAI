package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.dto.CreateManualJobRequest;
import com.hirelens.jobs.dto.JobIngestionRunResponse;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.ingestion.JobIngestionService;
import com.hirelens.jobs.service.ManualJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/jobs")
@Tag(name = "Job Ingestion", description = "Unified job catalog ingestion APIs")
@SecurityRequirement(name = "bearerAuth")
public class JobIngestionController {

    private final JobIngestionService ingestionService;
    private final ManualJobService manualJobService;

    public JobIngestionController(
            JobIngestionService ingestionService, ManualJobService manualJobService) {
        this.ingestionService = ingestionService;
        this.manualJobService = manualJobService;
    }

    @PostMapping("/ingestion/adzuna")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Trigger Adzuna job ingestion")
    public ApiResponse<JobIngestionRunResponse> triggerAdzunaIngestion() {
        return ApiResponse.ok(
                "Adzuna ingestion started",
                JobIngestionRunResponse.from(ingestionService.triggerAdzunaIngestion()));
    }

    @GetMapping("/ingestion/runs/{runId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get job ingestion run status")
    public ApiResponse<JobIngestionRunResponse> getIngestionRun(@PathVariable Long runId) {
        return ApiResponse.ok(JobIngestionRunResponse.from(ingestionService.getIngestionRun(runId)));
    }

    @PostMapping("/manual")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a manual job in the unified catalog")
    public ApiResponse<JobResponse> createManualJob(@Valid @RequestBody CreateManualJobRequest request) {
        return ApiResponse.ok("Manual job created", manualJobService.createManualJob(request));
    }
}
