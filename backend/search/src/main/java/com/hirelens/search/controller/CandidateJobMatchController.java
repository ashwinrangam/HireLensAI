package com.hirelens.search.controller;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.service.CandidateContextService;
import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.search.matching.CandidateJobSimilarityService;
import com.hirelens.search.matching.JobMatchFilter;
import com.hirelens.search.matching.dto.CandidateJobMatchesResponse;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/candidates/jobs")
public class CandidateJobMatchController {

    private final CandidateContextService candidateContextService;
    private final CandidateJobSimilarityService similarityService;

    public CandidateJobMatchController(
            CandidateContextService candidateContextService,
            CandidateJobSimilarityService similarityService) {
        this.candidateContextService = candidateContextService;
        this.similarityService = similarityService;
    }

    @GetMapping("/matches")
    public ResponseEntity<ApiResponse<CandidateJobMatchesResponse>> findMatches(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) RemoteStatus remote,
            @RequestParam(required = false) BigDecimal salaryMin,
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) String experienceLevel) {
        Candidate candidate = candidateContextService.requireCurrentCandidate();
        JobMatchFilter filter =
                new JobMatchFilter(
                        location,
                        remote,
                        salaryMin,
                        parseSkills(skills),
                        experienceLevel);
        CandidateJobMatchesResponse response =
                similarityService.findTopMatchesWithFallback(candidate.getId(), filter, limit);
        if (!response.embeddingAvailable()) {
            return ResponseEntity.unprocessableEntity().body(ApiResponse.ok(response.message(), response));
        }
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
