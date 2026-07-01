package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.common.model.PagedResponse;
import com.hirelens.jobs.dto.CandidateListItem;
import com.hirelens.jobs.dto.CandidateProfileSummary;
import com.hirelens.jobs.entity.ApplicationStatus;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.service.EmployerCandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer/candidates")
@Tag(name = "Employer Workspace Candidates", description = "Employer candidate review APIs")
@SecurityRequirement(name = "bearerAuth")
public class EmployerWorkspaceCandidateController {

    private final EmployerCandidateService candidateService;

    public EmployerWorkspaceCandidateController(EmployerCandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    @Operation(summary = "List candidates who applied to the employer's jobs")
    public ApiResponse<PagedResponse<CandidateListItem>> listCandidates(
            @Parameter(description = "Filter by job ID") @RequestParam(required = false)
                    Long jobId,
            @Parameter(description = "Filter by application status") @RequestParam(required = false)
                    ApplicationStatus status,
            @Parameter(description = "Filter by pipeline stage") @RequestParam(required = false)
                    PipelineStage stage,
            @Parameter(description = "Minimum AI match score") @RequestParam(required = false)
                    BigDecimal minMatchScore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(
                candidateService.listCandidates(
                        jobId, status, stage, minMatchScore, page, size));
    }

    @GetMapping("/{candidateId}")
    @Operation(summary = "View candidate profile summary for employer review")
    public ApiResponse<CandidateProfileSummary> getCandidateProfile(
            @PathVariable Long candidateId) {
        return ApiResponse.ok(candidateService.getCandidateProfile(candidateId));
    }
}
