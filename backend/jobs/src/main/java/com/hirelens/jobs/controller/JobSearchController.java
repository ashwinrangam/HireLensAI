package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.dto.search.JobDetailResponse;
import com.hirelens.jobs.dto.search.JobSearchFilterRequest;
import com.hirelens.jobs.dto.search.JobSearchResponse;
import com.hirelens.jobs.dto.search.JobSemanticSearchRequest;
import com.hirelens.jobs.search.JobSearchFilterMapper;
import com.hirelens.jobs.search.JobSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
@Tag(name = "Job Search", description = "Candidate-facing job search and discovery APIs")
@SecurityRequirement(name = "bearerAuth")
public class JobSearchController {

    private final JobSearchService jobSearchService;
    private final JobSearchFilterMapper filterMapper;

    public JobSearchController(JobSearchService jobSearchService, JobSearchFilterMapper filterMapper) {
        this.jobSearchService = jobSearchService;
        this.filterMapper = filterMapper;
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs by keyword and filters")
    public ApiResponse<JobSearchResponse> search(@ParameterObject JobSearchFilterRequest request) {
        return ApiResponse.ok(jobSearchService.keywordSearch(filterMapper.fromKeywordRequest(request)));
    }

    @PostMapping("/semantic-search")
    @Operation(summary = "Search jobs using natural language semantic query")
    public ApiResponse<JobSearchResponse> semanticSearch(
            @Valid @RequestBody JobSemanticSearchRequest request) {
        return ApiResponse.ok(jobSearchService.semanticSearch(filterMapper.fromSemanticRequest(request)));
    }

    @GetMapping("/{jobId}")
    @Operation(summary = "Get job details by ID")
    public ApiResponse<JobDetailResponse> getJob(@PathVariable Long jobId) {
        return ApiResponse.ok(jobSearchService.getJobDetail(jobId));
    }
}
