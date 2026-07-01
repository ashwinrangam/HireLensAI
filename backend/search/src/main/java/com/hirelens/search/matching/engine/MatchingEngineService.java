package com.hirelens.search.matching.engine;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.candidate.service.CandidateContextService;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.exception.UnauthorizedException;
import com.hirelens.common.model.PagedResponse;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.search.config.MatchingProperties;
import com.hirelens.search.matching.JobMatchFilter;
import com.hirelens.search.matching.engine.dto.CandidateJobRecommendationsResponse;
import com.hirelens.search.matching.engine.dto.CandidateMatchSummary;
import com.hirelens.search.matching.engine.dto.JobCandidateRecommendationsResponse;
import com.hirelens.search.matching.engine.dto.MatchExplanations;
import com.hirelens.search.matching.engine.dto.MatchScoreBreakdown;
import com.hirelens.search.matching.engine.dto.MatchScoreResponse;
import com.hirelens.search.matching.engine.dto.RankedCandidateMatchItem;
import com.hirelens.search.matching.engine.dto.RankedJobMatchItem;
import com.hirelens.search.matching.engine.scorer.FactorScorer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchingEngineService {

    private static final Logger log = LoggerFactory.getLogger(MatchingEngineService.class);

    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final MatchContextFactory contextFactory;
    private final List<FactorScorer> factorScorers;
    private final MatchingProperties matchingProperties;
    private final MatchExplanationBuilder matchExplanationBuilder;
    private final CandidateContextService candidateContextService;
    private final EmployerContextService employerContextService;
    private final MatchingEngineMetrics metrics;

    public MatchingEngineService(
            CandidateRepository candidateRepository,
            JobRepository jobRepository,
            MatchContextFactory contextFactory,
            List<FactorScorer> factorScorers,
            MatchingProperties matchingProperties,
            MatchExplanationBuilder matchExplanationBuilder,
            CandidateContextService candidateContextService,
            EmployerContextService employerContextService,
            MatchingEngineMetrics metrics) {
        this.candidateRepository = candidateRepository;
        this.jobRepository = jobRepository;
        this.contextFactory = contextFactory;
        this.factorScorers = factorScorers;
        this.matchingProperties = matchingProperties;
        this.matchExplanationBuilder = matchExplanationBuilder;
        this.candidateContextService = candidateContextService;
        this.employerContextService = employerContextService;
        this.metrics = metrics;
    }

    @Transactional(readOnly = true)
    public CandidateJobRecommendationsResponse rankJobsForCandidate(
            Long candidateId, JobMatchFilter filter, int page, int size) {
        long startedAt = System.nanoTime();
        try {
            List<Job> activeJobs = jobRepository.findByStatus(JobStatus.ACTIVE);
            List<RankedJobMatchItem> ranked = new ArrayList<>();

            for (Job job : activeJobs) {
                if (!MatchingFilterUtil.passesJobFilter(job, filter)) {
                    continue;
                }
                ComputedMatch computed = computeMatch(contextFactory.build(candidateId, job.getId()));
                ranked.add(
                        new RankedJobMatchItem(
                                JobResponse.from(job),
                                computed.totalScore(),
                                computed.breakdown(),
                                computed.explanations()));
            }

            ranked.sort(Comparator.comparingInt(RankedJobMatchItem::totalScore).reversed());
            Page<RankedJobMatchItem> resultPage = paginate(ranked, page, size);

            log.info(
                    "Ranked jobs for candidate candidateId={} resultCount={} page={} size={}",
                    candidateId,
                    ranked.size(),
                    page,
                    size);

            return new CandidateJobRecommendationsResponse(
                    PagedResponse.from(resultPage), filter);
        } finally {
            metrics.recordRequest("candidate_jobs", System.nanoTime() - startedAt);
        }
    }

    @Transactional(readOnly = true)
    public JobCandidateRecommendationsResponse rankCandidatesForJob(
            Long jobId, Long employerId, JobMatchFilter filter, int page, int size) {
        long startedAt = System.nanoTime();
        try {
            Job job =
                    jobRepository
                            .findByIdAndEmployerId(jobId, employerId)
                            .orElseThrow(() -> new NotFoundException("Job not found for employer"));

            List<RankedCandidateMatchItem> ranked = new ArrayList<>();
            for (Candidate candidate : candidateRepository.findAll()) {
                if (!candidate.isActive()) {
                    continue;
                }
                if (!MatchingFilterUtil.passesCandidateFilter(candidate, filter)) {
                    continue;
                }
                ComputedMatch computed =
                        computeMatch(contextFactory.build(candidate.getId(), job.getId()));
                ranked.add(
                        new RankedCandidateMatchItem(
                                CandidateMatchSummary.from(candidate),
                                computed.totalScore(),
                                computed.breakdown(),
                                computed.explanations()));
            }

            ranked.sort(Comparator.comparingInt(RankedCandidateMatchItem::totalScore).reversed());
            Page<RankedCandidateMatchItem> resultPage = paginate(ranked, page, size);

            log.info(
                    "Ranked candidates for job jobId={} employerId={} resultCount={}",
                    jobId,
                    employerId,
                    ranked.size());

            return new JobCandidateRecommendationsResponse(jobId, PagedResponse.from(resultPage));
        } finally {
            metrics.recordRequest("job_candidates", System.nanoTime() - startedAt);
        }
    }

    @Transactional(readOnly = true)
    public MatchScoreResponse scorePair(Long candidateId, Long jobId) {
        long startedAt = System.nanoTime();
        try {
            MatchContext context = contextFactory.build(candidateId, jobId);
            return score(context, candidateId, jobId, startedAt, "pair");
        } finally {
            // metrics recorded in score()
        }
    }

    @Transactional(readOnly = true)
    public MatchScoreResponse score(MatchContext context) {
        return score(context, context.candidate().getId(), context.job().getId(), System.nanoTime(), "context");
    }

    public List<FactorScore> scoreFactors(MatchContext context) {
        List<FactorScore> factorScores = new ArrayList<>();
        for (FactorScorer scorer : factorScorers) {
            if ("vector".equals(scorer.factorName()) && !context.hasVectorEmbeddings()) {
                continue;
            }
            factorScores.add(scorer.score(context));
        }
        return factorScores;
    }

    private MatchScoreResponse score(
            MatchContext context, Long candidateId, Long jobId, long startedAt, String metricKey) {
        try {
            ComputedMatch computed = computeMatch(context);
            log.info(
                    "Scored pair candidateId={} jobId={} totalScore={}",
                    candidateId,
                    jobId,
                    computed.totalScore());
            return new MatchScoreResponse(
                    candidateId,
                    jobId,
                    computed.totalScore(),
                    computed.breakdown(),
                    computed.explanations());
        } finally {
            metrics.recordRequest(metricKey, System.nanoTime() - startedAt);
        }
    }

    public CandidateJobRecommendationsResponse rankJobsForCurrentCandidate(
            JobMatchFilter filter, int page, int size) {
        Candidate candidate = candidateContextService.requireCurrentCandidate();
        return rankJobsForCandidate(candidate.getId(), filter, page, size);
    }

    public JobCandidateRecommendationsResponse rankCandidatesForEmployerJob(
            Long jobId, JobMatchFilter filter, int page, int size) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        return rankCandidatesForJob(jobId, employer.getId(), filter, page, size);
    }

    public MatchScoreResponse scorePairWithAuthorization(Long candidateId, Long jobId) {
        AuthenticatedUser user = candidateContextService.requireAuthenticatedUser();
        authorizeScoreRequest(user, candidateId, jobId);
        return scorePair(candidateId, jobId);
    }

    public int defaultPageSize() {
        return Math.max(1, matchingProperties.getTopNDefault());
    }

    private void authorizeScoreRequest(AuthenticatedUser user, Long candidateId, Long jobId) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.CANDIDATE) {
            Candidate candidate = candidateContextService.requireCurrentCandidate();
            if (!candidate.getId().equals(candidateId)) {
                throw new UnauthorizedException("Candidates may only score their own profile");
            }
            return;
        }
        if (user.getRole() == Role.EMPLOYER_ADMIN || user.getRole() == Role.RECRUITER) {
            Employer employer = employerContextService.requireActiveEmployerProfile();
            jobRepository
                    .findByIdAndEmployerId(jobId, employer.getId())
                    .orElseThrow(
                            () ->
                                    new UnauthorizedException(
                                            "Employers may only score candidates against their own jobs"));
            return;
        }
        throw new UnauthorizedException("Not authorized to score candidate-job pairs");
    }

    private ComputedMatch computeMatch(MatchContext context) {
        Map<String, FactorScore> factorScores = new HashMap<>();
        for (FactorScorer scorer : factorScorers) {
            if ("vector".equals(scorer.factorName()) && !context.hasVectorEmbeddings()) {
                continue;
            }
            FactorScore score = scorer.score(context);
            factorScores.put(score.factor(), score);
        }

        MatchingProperties.Weights configured = matchingProperties.getWeights();
        Map<String, Integer> weights = effectiveWeights(configured, context.hasVectorEmbeddings());

        int skillsScore = weightedFactorScore(factorScores.get("skills"), weights.get("skills"));
        int experienceScore =
                weightedFactorScore(factorScores.get("experience"), weights.get("experience"));
        int domainScore = weightedFactorScore(factorScores.get("domain"), weights.get("domain"));
        int locationScore = weightedFactorScore(factorScores.get("location"), weights.get("location"));
        int salaryScore = weightedFactorScore(factorScores.get("salary"), weights.get("salary"));

        Integer vectorScore = null;
        if (factorScores.containsKey("vector")) {
            vectorScore = weightedFactorScore(factorScores.get("vector"), weights.get("vector"));
        }

        int totalScore = skillsScore + experienceScore + domainScore + locationScore + salaryScore;
        if (vectorScore != null) {
            totalScore += vectorScore;
        }
        totalScore = Math.min(100, totalScore);

        MatchScoreBreakdown breakdown =
                new MatchScoreBreakdown(
                        skillsScore, experienceScore, domainScore, locationScore, salaryScore, vectorScore);
        MatchExplanations explanations = matchExplanationBuilder.buildExplanations(context, factorScores);

        return new ComputedMatch(totalScore, breakdown, explanations);
    }

    private Map<String, Integer> effectiveWeights(
            MatchingProperties.Weights configured, boolean vectorAvailable) {
        Map<String, Integer> weights = new HashMap<>();
        weights.put("skills", configured.getSkills());
        weights.put("experience", configured.getExperience());
        weights.put("domain", configured.getDomain());
        weights.put("location", configured.getLocation());
        weights.put("salary", configured.getSalary());

        if (vectorAvailable) {
            weights.put("vector", configured.getVector());
            return weights;
        }

        int redistributable = configured.getVector();
        if (redistributable <= 0) {
            return weights;
        }

        int baseTotal =
                configured.getSkills()
                        + configured.getExperience()
                        + configured.getDomain()
                        + configured.getLocation()
                        + configured.getSalary();
        if (baseTotal == 0) {
            return weights;
        }

        for (Map.Entry<String, Integer> entry : weights.entrySet()) {
            int extra = (int) Math.round((entry.getValue() * (double) redistributable) / baseTotal);
            entry.setValue(entry.getValue() + extra);
        }
        return weights;
    }

    private int weightedFactorScore(FactorScore factorScore, Integer weight) {
        if (factorScore == null || weight == null || weight <= 0) {
            return 0;
        }
        return (int) Math.round(factorScore.rawScore() * weight);
    }

    private <T> Page<T> paginate(List<T> items, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, size);
        int fromIndex = Math.min(items.size(), safePage * safeSize);
        int toIndex = Math.min(items.size(), fromIndex + safeSize);
        return new PageImpl<>(items.subList(fromIndex, toIndex), PageRequest.of(safePage, safeSize), items.size());
    }

    private record ComputedMatch(
            int totalScore, MatchScoreBreakdown breakdown, MatchExplanations explanations) {}
}
