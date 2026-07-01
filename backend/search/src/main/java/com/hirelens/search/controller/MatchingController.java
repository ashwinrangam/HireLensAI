package com.hirelens.search.controller;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.service.CandidateContextService;
import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.search.matching.JobMatchFilter;
import com.hirelens.search.matching.engine.MatchingEngineService;
import com.hirelens.search.matching.engine.dto.CandidateJobRecommendationsResponse;
import com.hirelens.search.matching.engine.dto.JobCandidateRecommendationsResponse;
import com.hirelens.search.matching.engine.dto.MatchScoreResponse;
import com.hirelens.search.matching.engine.dto.ScorePairRequest;
import com.hirelens.search.matching.explanation.ExplainableMatchingService;
import com.hirelens.search.matching.explanation.dto.ExplainPairRequest;
import com.hirelens.search.matching.explanation.dto.MatchExplanationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matching")
@Tag(name = "Matching Engine", description = "Rule-based and vector-augmented candidate-job matching")
@SecurityRequirement(name = "bearerAuth")
public class MatchingController {

    private final MatchingEngineService matchingEngineService;
    private final ExplainableMatchingService explainableMatchingService;
    private final CandidateContextService candidateContextService;

    public MatchingController(
            MatchingEngineService matchingEngineService,
            ExplainableMatchingService explainableMatchingService,
            CandidateContextService candidateContextService) {
        this.matchingEngineService = matchingEngineService;
        this.explainableMatchingService = explainableMatchingService;
        this.candidateContextService = candidateContextService;
    }

    @GetMapping("/candidate/jobs")
    @Operation(summary = "Rank active jobs for the logged-in candidate")
    public ApiResponse<CandidateJobRecommendationsResponse> rankJobsForCandidate(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) RemoteStatus remote,
            @RequestParam(required = false) BigDecimal salaryMin,
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) String experienceLevel) {
        int pageSize = size != null ? size : matchingEngineService.defaultPageSize();
        JobMatchFilter filter =
                new JobMatchFilter(
                        location, remote, salaryMin, parseSkills(skills), experienceLevel);
        return ApiResponse.ok(
                matchingEngineService.rankJobsForCurrentCandidate(filter, page, pageSize));
    }

    @GetMapping("/jobs/{jobId}/candidates")
    @Operation(summary = "Rank candidates for an employer-owned job")
    public ApiResponse<JobCandidateRecommendationsResponse> rankCandidatesForJob(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) RemoteStatus remote,
            @RequestParam(required = false) BigDecimal salaryMin,
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) String experienceLevel) {
        int pageSize = size != null ? size : matchingEngineService.defaultPageSize();
        JobMatchFilter filter =
                new JobMatchFilter(
                        location, remote, salaryMin, parseSkills(skills), experienceLevel);
        return ApiResponse.ok(
                matchingEngineService.rankCandidatesForEmployerJob(jobId, filter, page, pageSize));
    }

    @PostMapping("/score")
    @Operation(summary = "Score a candidate-job pair with factor breakdown")
    public ApiResponse<MatchScoreResponse> scorePair(@Valid @RequestBody ScorePairRequest request) {
        return ApiResponse.ok(
                matchingEngineService.scorePairWithAuthorization(
                        request.candidateId(), request.jobId()));
    }

    @GetMapping("/jobs/{jobId}/explanation")
    @Operation(summary = "Explain why the logged-in candidate matches a job")
    public ApiResponse<MatchExplanationResponse> explainJobForCandidate(@PathVariable Long jobId) {
        Candidate candidate = candidateContextService.requireCurrentCandidate();
        return ApiResponse.ok(
                explainableMatchingService.explainForCandidate(candidate.getId(), jobId));
    }

    @PostMapping("/explain")
    @Operation(summary = "Explain a candidate-job pair for a selected audience")
    public ApiResponse<MatchExplanationResponse> explainPair(
            @Valid @RequestBody ExplainPairRequest request) {
        return ApiResponse.ok(
                explainableMatchingService.explainPair(
                        request.candidateId(), request.jobId(), request.audience()));
    }

    private List<String> parseSkills(String skills) {
        if (skills == null || skills.isBlank()) {
            return List.of();
        }
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }
}
