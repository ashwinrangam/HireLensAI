package com.hirelens.search.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.search.matching.explanation.ExplainableMatchingService;
import com.hirelens.search.matching.explanation.dto.MatchExplanationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer/applications")
@Tag(name = "Employer Application Explanations", description = "Explainable AI for recruiter application review")
@SecurityRequirement(name = "bearerAuth")
public class EmployerApplicationExplanationController {

    private final ExplainableMatchingService explainableMatchingService;
    private final EmployerContextService employerContextService;

    public EmployerApplicationExplanationController(
            ExplainableMatchingService explainableMatchingService,
            EmployerContextService employerContextService) {
        this.explainableMatchingService = explainableMatchingService;
        this.employerContextService = employerContextService;
    }

    @GetMapping("/{applicationId}/explanation")
    @Operation(summary = "Explain why a candidate matches the job for this application")
    public ApiResponse<MatchExplanationResponse> explainApplication(
            @PathVariable Long applicationId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        return ApiResponse.ok(
                explainableMatchingService.explainForRecruiter(applicationId, employer.getId()));
    }
}
