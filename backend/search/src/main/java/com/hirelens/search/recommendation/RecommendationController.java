package com.hirelens.search.recommendation;

import com.hirelens.candidate.service.CandidateContextService;
import com.hirelens.common.model.ApiResponse;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.search.config.RecommendationProperties;
import com.hirelens.search.recommendation.dto.CandidateRecommendationItem;
import com.hirelens.search.recommendation.dto.JobRecommendationItem;
import com.hirelens.search.recommendation.dto.PaginatedRecommendationsResponse;
import com.hirelens.search.recommendation.dto.RecommendationJobFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
@Tag(name = "Recommendations", description = "Personalized job and candidate recommendations")
public class RecommendationController {

    private final CandidateContextService candidateContextService;
    private final EmployerContextService employerContextService;
    private final RecommendationEngineService recommendationEngineService;
    private final RecommendationProperties properties;

    public RecommendationController(
            CandidateContextService candidateContextService,
            EmployerContextService employerContextService,
            RecommendationEngineService recommendationEngineService,
            RecommendationProperties properties) {
        this.candidateContextService = candidateContextService;
        this.employerContextService = employerContextService;
        this.recommendationEngineService = recommendationEngineService;
        this.properties = properties;
    }

    @GetMapping("/jobs")
    @Operation(summary = "Get recommended jobs for the logged-in candidate")
    public ResponseEntity<ApiResponse<PaginatedRecommendationsResponse<JobRecommendationItem>>>
            recommendJobs(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(required = false) Integer size,
                    @RequestParam(required = false) String location,
                    @RequestParam(required = false) RemoteStatus remote,
                    @RequestParam(required = false) BigDecimal salaryMin,
                    @RequestParam(required = false) BigDecimal salaryMax,
                    @RequestParam(required = false) String skills,
                    @RequestParam(required = false) String experienceLevel,
                    @RequestParam(required = false) EmploymentType employmentType,
                    @RequestParam(required = false) Instant postedSince) {
        var candidate = candidateContextService.requireCurrentCandidate();
        int pageSize = size != null ? size : properties.getDefaultPageSize();
        RecommendationJobFilter filter =
                new RecommendationJobFilter(
                        location,
                        remote,
                        salaryMin,
                        salaryMax,
                        parseSkills(skills),
                        experienceLevel,
                        employmentType,
                        postedSince);
        var response =
                recommendationEngineService.recommendJobsForCandidate(
                        candidate.getId(), filter, page, pageSize);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/jobs/{jobId}/candidates")
    @Operation(summary = "Get recommended candidates for an employer job")
    public ResponseEntity<ApiResponse<PaginatedRecommendationsResponse<CandidateRecommendationItem>>>
            recommendCandidates(
                    @PathVariable Long jobId,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(required = false) Integer size,
                    @RequestParam(required = false) String location,
                    @RequestParam(required = false) String skills) {
        var employer = employerContextService.requireActiveEmployerProfile();
        int pageSize = size != null ? size : properties.getDefaultPageSize();
        RecommendationJobFilter filter =
                new RecommendationJobFilter(
                        location, null, null, null, parseSkills(skills), null, null, null);
        var response =
                recommendationEngineService.recommendCandidatesForJob(
                        jobId, employer.getId(), filter, page, pageSize);
        return ResponseEntity.ok(ApiResponse.ok(response));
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
