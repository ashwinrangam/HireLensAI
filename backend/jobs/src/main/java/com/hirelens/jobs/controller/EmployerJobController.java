package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.dto.CreateEmployerJobRequest;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.service.EmployerJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employers/jobs")
@Tag(name = "Employer Jobs", description = "Employer job catalog APIs")
@SecurityRequirement(name = "bearerAuth")
public class EmployerJobController {

    private final EmployerJobService employerJobService;

    public EmployerJobController(EmployerJobService employerJobService) {
        this.employerJobService = employerJobService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an employer job in the unified catalog")
    public ApiResponse<JobResponse> createJob(@Valid @RequestBody CreateEmployerJobRequest request) {
        return ApiResponse.ok("Employer job created", employerJobService.createJob(request));
    }
}
