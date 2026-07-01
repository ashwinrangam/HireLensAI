package com.hirelens.search.controller;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.candidate.service.CandidateContextService;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.exception.UnauthorizedException;
import com.hirelens.common.model.ApiResponse;
import com.hirelens.search.matching.CandidateJobSimilarityService;
import com.hirelens.search.matching.dto.JobSimilarityRequest;
import com.hirelens.search.matching.dto.JobSimilarityResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobSimilarityController {

    private final CandidateContextService candidateContextService;
    private final CandidateRepository candidateRepository;
    private final CandidateJobSimilarityService similarityService;

    public JobSimilarityController(
            CandidateContextService candidateContextService,
            CandidateRepository candidateRepository,
            CandidateJobSimilarityService similarityService) {
        this.candidateContextService = candidateContextService;
        this.candidateRepository = candidateRepository;
        this.similarityService = similarityService;
    }

    @PostMapping("/similarity")
    public ApiResponse<JobSimilarityResponse> compareSimilarity(
            @Valid @RequestBody JobSimilarityRequest request) {
        AuthenticatedUser user = candidateContextService.requireAuthenticatedUser();
        Long candidateId = resolveCandidateId(user, request.candidateId());
        JobSimilarityResponse response = similarityService.compareWithJobs(candidateId, request.jobIds());
        return ApiResponse.ok(response);
    }

    private Long resolveCandidateId(AuthenticatedUser user, Long requestedCandidateId) {
        if (user.getRole() == Role.ADMIN) {
            if (requestedCandidateId == null) {
                throw new UnauthorizedException("candidateId is required for admin similarity requests");
            }
            candidateRepository
                    .findById(requestedCandidateId)
                    .orElseThrow(() -> new NotFoundException("Candidate not found: " + requestedCandidateId));
            return requestedCandidateId;
        }
        if (user.getRole() != Role.CANDIDATE) {
            throw new UnauthorizedException("Candidate or admin access required");
        }
        if (requestedCandidateId != null) {
            Candidate current = candidateContextService.requireCurrentCandidate();
            if (!current.getId().equals(requestedCandidateId)) {
                throw new UnauthorizedException("Candidates may only compare their own profile");
            }
        }
        return candidateContextService.requireCurrentCandidate().getId();
    }
}
