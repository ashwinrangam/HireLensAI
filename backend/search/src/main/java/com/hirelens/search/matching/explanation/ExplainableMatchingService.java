package com.hirelens.search.matching.explanation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.service.CandidateContextService;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.exception.UnauthorizedException;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.repository.JobApplicationRepository;
import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.MatchContextFactory;
import com.hirelens.search.matching.engine.MatchingEngineService;
import com.hirelens.search.matching.engine.dto.MatchScoreResponse;
import com.hirelens.search.matching.explanation.dto.MatchExplanationResponse;
import com.hirelens.search.matching.explanation.dto.MissingSkills;
import com.hirelens.search.matching.explanation.entity.MatchExplanation;
import com.hirelens.search.matching.explanation.repository.MatchExplanationRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExplainableMatchingService {

    private static final Logger log = LoggerFactory.getLogger(ExplainableMatchingService.class);

    private final MatchingEngineService matchingEngineService;
    private final MatchContextFactory matchContextFactory;
    private final MissingSkillsDetector missingSkillsDetector;
    private final MatchExplanationGenerator matchExplanationGenerator;
    private final MatchExplanationSourceHashComputer sourceHashComputer;
    private final MatchExplanationRepository matchExplanationRepository;
    private final MatchExplanationMetrics metrics;
    private final ObjectMapper objectMapper;
    private final CandidateContextService candidateContextService;
    private final EmployerContextService employerContextService;
    private final JobApplicationRepository jobApplicationRepository;

    public ExplainableMatchingService(
            MatchingEngineService matchingEngineService,
            MatchContextFactory matchContextFactory,
            MissingSkillsDetector missingSkillsDetector,
            MatchExplanationGenerator matchExplanationGenerator,
            MatchExplanationSourceHashComputer sourceHashComputer,
            MatchExplanationRepository matchExplanationRepository,
            MatchExplanationMetrics metrics,
            ObjectMapper objectMapper,
            CandidateContextService candidateContextService,
            EmployerContextService employerContextService,
            JobApplicationRepository jobApplicationRepository) {
        this.matchingEngineService = matchingEngineService;
        this.matchContextFactory = matchContextFactory;
        this.missingSkillsDetector = missingSkillsDetector;
        this.matchExplanationGenerator = matchExplanationGenerator;
        this.sourceHashComputer = sourceHashComputer;
        this.matchExplanationRepository = matchExplanationRepository;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
        this.candidateContextService = candidateContextService;
        this.employerContextService = employerContextService;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    @Transactional
    public MatchExplanationResponse explainForCandidate(Long candidateId, Long jobId) {
        verifyCandidateOwnership(candidateId);
        return explainPair(candidateId, jobId, MatchExplanationAudience.CANDIDATE, null);
    }

    @Transactional
    public MatchExplanationResponse explainForRecruiter(Long applicationId, Long employerId) {
        JobApplication application =
                jobApplicationRepository
                        .findByIdAndEmployerId(applicationId, employerId)
                        .orElseThrow(() -> new NotFoundException("Application not found"));

        Long candidateId = application.getCandidate().getId();
        Long jobId = application.getJob().getId();
        return explainPair(candidateId, jobId, MatchExplanationAudience.RECRUITER, applicationId);
    }

    @Transactional
    public MatchExplanationResponse explainPair(
            Long candidateId, Long jobId, MatchExplanationAudience audience) {
        verifyExplainPairAccess(candidateId, audience);
        return explainPair(candidateId, jobId, audience, null);
    }

    private MatchExplanationResponse explainPair(
            Long candidateId,
            Long jobId,
            MatchExplanationAudience audience,
            Long applicationId) {
        long startedAt = System.nanoTime();
        MatchContext context = matchContextFactory.build(candidateId, jobId);
        String currentHash = sourceHashComputer.compute(context);

        MatchExplanation cached =
                matchExplanationRepository
                        .findTopByCandidateIdAndJobIdAndAudienceOrderByVersionDesc(
                                candidateId, jobId, audience)
                        .orElse(null);

        if (cached != null && currentHash.equals(cached.getSourceHash())) {
            metrics.recordRequest(System.nanoTime() - startedAt, true);
            MatchExplanationResponse cachedResponse = deserialize(cached.getExplanationJson());
            return withStaleFlag(cachedResponse, false);
        }

        boolean stale = cached != null && !currentHash.equals(cached.getSourceHash());
        MatchExplanationResponse response = buildFreshExplanation(context, audience, stale);

        saveCache(candidateId, jobId, applicationId, audience, currentHash, response, cached);
        metrics.recordRequest(System.nanoTime() - startedAt, false);
        log.info(
                "Generated match explanation candidateId={} jobId={} audience={} stale={}",
                candidateId,
                jobId,
                audience,
                stale);
        return response;
    }

    private MatchExplanationResponse buildFreshExplanation(
            MatchContext context, MatchExplanationAudience audience, boolean stale) {
        MatchScoreResponse score = matchingEngineService.score(context);
        List<FactorScore> factorScores = matchingEngineService.scoreFactors(context);
        MissingSkills missingSkills = missingSkillsDetector.detect(context);
        return matchExplanationGenerator.generate(
                score, context, factorScores, missingSkills, audience, stale);
    }

    private void saveCache(
            Long candidateId,
            Long jobId,
            Long applicationId,
            MatchExplanationAudience audience,
            String sourceHash,
            MatchExplanationResponse response,
            MatchExplanation previous) {
        MatchExplanation entity = new MatchExplanation();
        entity.setCandidateId(candidateId);
        entity.setJobId(jobId);
        entity.setApplicationId(applicationId);
        entity.setAudience(audience);
        entity.setSourceHash(sourceHash);
        entity.setExplanationJson(serialize(response));
        entity.setVersion(previous == null ? 1 : previous.getVersion() + 1);
        matchExplanationRepository.save(entity);
    }

    private void verifyCandidateOwnership(Long candidateId) {
        AuthenticatedUser user = candidateContextService.requireAuthenticatedUser();
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        var candidate = candidateContextService.requireActiveCandidateProfile();
        if (!candidate.getId().equals(candidateId)) {
            throw new UnauthorizedException("You can only view explanations for your own profile");
        }
    }

    private void verifyExplainPairAccess(Long candidateId, MatchExplanationAudience audience) {
        AuthenticatedUser user = candidateContextService.requireAuthenticatedUser();
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (audience == MatchExplanationAudience.CANDIDATE) {
            verifyCandidateOwnership(candidateId);
            return;
        }
        Employer employer = employerContextService.requireActiveEmployerProfile();
        jobApplicationRepository
                .findFirstByEmployerIdAndCandidateIdOrderByAppliedAtDesc(employer.getId(), candidateId)
                .orElseThrow(
                        () ->
                                new UnauthorizedException(
                                        "Recruiter explanations require an application in your workspace"));
    }

    private MatchExplanationResponse deserialize(String json) {
        try {
            return objectMapper.readValue(json, MatchExplanationResponse.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to deserialize cached explanation", ex);
        }
    }

    private String serialize(MatchExplanationResponse response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize explanation", ex);
        }
    }

    private MatchExplanationResponse withStaleFlag(
            MatchExplanationResponse response, boolean stale) {
        return new MatchExplanationResponse(
                response.totalScore(),
                response.scoreBreakdown(),
                response.matchedFactors(),
                response.missingSkills(),
                response.positiveContributors(),
                response.negativeContributors(),
                response.narrativeSummary(),
                response.audience(),
                stale,
                response.disclaimer());
    }
}
