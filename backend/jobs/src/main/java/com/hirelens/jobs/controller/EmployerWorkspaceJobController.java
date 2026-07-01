package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.common.model.PagedResponse;
import com.hirelens.jobs.dto.CreateEmployerJobRequest;
import com.hirelens.jobs.dto.EmployerJobListResponse;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.dto.UpdateJobRequest;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.service.EmployerWorkspaceJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer/jobs")
@Tag(name = "Employer Workspace Jobs", description = "Employer workspace job management APIs")
@SecurityRequirement(name = "bearerAuth")
public class EmployerWorkspaceJobController {

    private final EmployerWorkspaceJobService workspaceJobService;

    public EmployerWorkspaceJobController(EmployerWorkspaceJobService workspaceJobService) {
        this.workspaceJobService = workspaceJobService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a job for the authenticated employer")
    public ApiResponse<JobResponse> createJob(@Valid @RequestBody CreateEmployerJobRequest request) {
        return ApiResponse.ok("Job created", workspaceJobService.createJob(request));
    }

    @GetMapping
    @Operation(summary = "List jobs owned by the authenticated employer")
    public ApiResponse<EmployerJobListResponse> listJobs(
            @Parameter(description = "Filter by job status") @RequestParam(required = false)
                    JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(workspaceJobService.listJobs(status, page, size));
    }

    @GetMapping("/{jobId}")
    @Operation(summary = "Get job details for an employer-owned job")
    public ApiResponse<JobResponse> getJob(@PathVariable Long jobId) {
        return ApiResponse.ok(workspaceJobService.getJob(jobId));
    }

    @PutMapping("/{jobId}")
    @Operation(summary = "Update an employer-owned job")
    public ApiResponse<JobResponse> updateJob(
            @PathVariable Long jobId, @Valid @RequestBody UpdateJobRequest request) {
        return ApiResponse.ok("Job updated", workspaceJobService.updateJob(jobId, request));
    }

    @PatchMapping("/{jobId}/close")
    @Operation(summary = "Close an employer-owned job")
    public ApiResponse<JobResponse> closeJob(@PathVariable Long jobId) {
        return ApiResponse.ok("Job closed", workspaceJobService.closeJob(jobId));
    }
}
