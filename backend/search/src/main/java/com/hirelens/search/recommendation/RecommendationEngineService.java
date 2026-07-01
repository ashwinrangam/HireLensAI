package com.hirelens.search.recommendation;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.profile.ProfileCompletenessInput;
import com.hirelens.candidate.profile.ProfileCompletenessScorer;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.exception.UnauthorizedException;
import com.hirelens.common.profile.ProfileCompletenessEnrichmentReader;
import com.hirelens.common.profile.ProfileCompletenessEnrichmentSnapshot;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.search.config.RecommendationProperties;
import com.hirelens.search.matching.engine.MatchingFilterUtil;
import com.hirelens.search.matching.engine.MatchExplanationBuilder;
import com.hirelens.search.matching.engine.MatchingEngineService;
import com.hirelens.search.matching.engine.dto.MatchExplanations;
import com.hirelens.search.matching.engine.dto.MatchScoreResponse;
import com.hirelens.search.recommendation.dto.CandidateRecommendationItem;
import com.hirelens.search.recommendation.dto.CompactScoreBreakdown;
import com.hirelens.search.recommendation.dto.JobRecommendationItem;
import com.hirelens.search.recommendation.dto.PaginatedRecommendationsResponse;
import com.hirelens.search.recommendation.dto.RecommendationJobFilter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendationEngineService {

    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final MatchingEngineService matchingEngineService;
    private final MatchExplanationBuilder matchExplanationBuilder;
    private final ProfileCompletenessScorer profileCompletenessScorer;
    private final ObjectProvider<ProfileCompletenessEnrichmentReader> enrichmentReaderProvider;
    private final RecommendationRankingStrategy rankingStrategy;
    private final RecommendationProperties properties;
    private final RecommendationMetrics metrics;

    public RecommendationEngineService(
            JobRepository jobRepository,
            CandidateRepository candidateRepository,
            MatchingEngineService matchingEngineService,
            MatchExplanationBuilder matchExplanationBuilder,
            ProfileCompletenessScorer profileCompletenessScorer,
            ObjectProvider<ProfileCompletenessEnrichmentReader> enrichmentReaderProvider,
            RecommendationRankingStrategy rankingStrategy,
            RecommendationProperties properties,
            RecommendationMetrics metrics) {
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
        this.matchingEngineService = matchingEngineService;
        this.matchExplanationBuilder = matchExplanationBuilder;
        this.profileCompletenessScorer = profileCompletenessScorer;
        this.enrichmentReaderProvider = enrichmentReaderProvider;
        this.rankingStrategy = rankingStrategy;
        this.properties = properties;
        this.metrics = metrics;
    }

    @Transactional(readOnly = true)
    public PaginatedRecommendationsResponse<JobRecommendationItem> recommendJobsForCandidate(
            Long candidateId, RecommendationJobFilter filter, int page, int size) {
        Candidate candidate =
                candidateRepository
                        .findById(candidateId)
                        .filter(Candidate::isActive)
                        .orElseThrow(() -> new NotFoundException("Candidate not found"));

        int poolLimit = properties.getScoringPoolLimit();
        Instant now = Instant.now();
        int candidateCompleteness = resolveCompletenessPercent(candidate);

        List<ScoredJobRecommendation> scored =
                jobRepository.findByStatus(JobStatus.ACTIVE).stream()
                        .filter(job -> passesRecommendationFilter(job, filter))
                        .limit(poolLimit)
                        .map(
                                job -> {
                                    MatchScoreResponse match =
                                            matchingEngineService.scorePair(candidate.getId(), job.getId());
                                    double vectorScore =
                                            match.breakdown().vector() != null
                                                    ? match.breakdown().vector()
                                                    : 0.0;
                                    double freshness =
                                            FreshnessScoreCalculator.jobFreshnessScore(
                                                    job.getPostedAt(), now);
                                    var inputs =
                                            new RecommendationRankingStrategy.ScoreInputs(
                                                    match.totalScore(),
                                                    vectorScore,
                                                    freshness * 100.0,
                                                    candidateCompleteness);
                                    int composite =
                                            rankingStrategy.compositeScorePercent(
                                                    inputs, properties.getWeights());
                                    String summary =
                                            matchExplanationBuilder.summarize(
                                                    match.explanations());
                                    CompactScoreBreakdown breakdown =
                                            CompactScoreBreakdown.fromMatchBreakdown(
                                                    match.breakdown(),
                                                    (int) Math.round(freshness * 100.0),
                                                    candidateCompleteness);
                                    return new ScoredJobRecommendation(job, composite, summary, breakdown);
                                })
                        .sorted(
                                Comparator.comparingInt(ScoredJobRecommendation::compositeScore)
                                        .reversed())
                        .toList();

        metrics.recordJobRecommendations();
        return PaginatedRecommendationsResponse.of(toJobItems(scored), page, size);
    }

    @Transactional(readOnly = true)
    public PaginatedRecommendationsResponse<CandidateRecommendationItem> recommendCandidatesForJob(
            Long jobId, Long employerId, RecommendationJobFilter filter, int page, int size) {
        Job job =
                jobRepository
                        .findByIdAndEmployerId(jobId, employerId)
                        .orElseThrow(
                                () ->
                                        new UnauthorizedException(
                                                "Job not found or not owned by employer"));

        if (job.getStatus() != JobStatus.ACTIVE) {
            throw new NotFoundException("Job is not active");
        }

        int poolLimit = properties.getScoringPoolLimit();
        Instant now = Instant.now();

        List<ScoredCandidateRecommendation> scored = new ArrayList<>();
        for (Candidate candidate : candidateRepository.findByActiveTrue()) {
            if (scored.size() >= poolLimit) {
                break;
            }
            if (!passesCandidateFilter(candidate, filter)) {
                continue;
            }

            MatchScoreResponse match = matchingEngineService.scorePair(candidate.getId(), job.getId());
            double vectorScore =
                    match.breakdown().vector() != null ? match.breakdown().vector() : 0.0;
            int completeness = resolveCompletenessPercent(candidate);
            double freshness =
                    FreshnessScoreCalculator.profileFreshnessScore(candidate.getUpdatedAt(), now);
            var inputs =
                    new RecommendationRankingStrategy.ScoreInputs(
                            match.totalScore(),
                            vectorScore,
                            freshness * 100.0,
                            completeness);
            int composite =
                    rankingStrategy.compositeScorePercent(inputs, properties.getWeights());
            MatchExplanations explanations = match.explanations();
            scored.add(
                    new ScoredCandidateRecommendation(
                            candidate,
                            composite,
                            matchExplanationBuilder.summarize(explanations),
                            matchExplanationBuilder.extractStrengths(explanations),
                            matchExplanationBuilder.extractMissingSkills(explanations)));
        }

        scored.sort(
                Comparator.comparingInt(ScoredCandidateRecommendation::fitScore).reversed());

        metrics.recordCandidateRecommendations();
        return PaginatedRecommendationsResponse.of(toCandidateItems(scored), page, size);
    }

    static boolean passesRecommendationFilter(Job job, RecommendationJobFilter filter) {
        if (!MatchingFilterUtil.passesJobFilter(job, filter.toJobMatchFilter())) {
            return false;
        }
        if (filter.salaryMax() != null && job.getSalaryMin() != null
                && job.getSalaryMin().compareTo(filter.salaryMax()) > 0) {
            return false;
        }
        if (filter.employmentType() != null && job.getEmploymentType() != filter.employmentType()) {
            return false;
        }
        if (filter.postedSince() != null) {
            Instant postedAt = job.getPostedAt();
            if (postedAt == null || postedAt.isBefore(filter.postedSince())) {
                return false;
            }
        }
        return true;
    }

    private boolean passesCandidateFilter(Candidate candidate, RecommendationJobFilter filter) {
        if (filter.location() != null && !filter.location().isBlank()) {
            String candidateLocation = candidate.getLocation();
            if (candidateLocation == null
                    || !candidateLocation
                            .toLowerCase(Locale.ROOT)
                            .contains(filter.location().toLowerCase(Locale.ROOT))) {
                return false;
            }
        }
        if (filter.skills() != null && !filter.skills().isEmpty()) {
            List<String> candidateSkills = candidate.getSkills();
            if (candidateSkills == null || candidateSkills.isEmpty()) {
                return false;
            }
            boolean overlap =
                    candidateSkills.stream()
                            .map(skill -> skill.toLowerCase(Locale.ROOT))
                            .anyMatch(
                                    skill ->
                                            filter.skills().stream()
                                                    .map(value -> value.toLowerCase(Locale.ROOT))
                                                    .anyMatch(value -> value.equals(skill)));
            if (!overlap) {
                return false;
            }
        }
        return true;
    }

    private int resolveCompletenessPercent(Candidate candidate) {
        ProfileCompletenessEnrichmentSnapshot enrichment = loadEnrichmentSnapshot(candidate.getId());
        ProfileCompletenessInput input =
                new ProfileCompletenessInput(
                        candidate.getHeadline(),
                        candidate.getLocation(),
                        candidate.getPhone(),
                        candidate.getContactEmail(),
                        candidate.getExperienceSummary(),
                        candidate.getSkills(),
                        false,
                        null,
                        enrichment.hasEnrichmentSkills(),
                        enrichment.hasEnrichmentExperience(),
                        enrichment.enrichmentReviewed());
        return profileCompletenessScorer.score(input).totalPercentage();
    }

    private ProfileCompletenessEnrichmentSnapshot loadEnrichmentSnapshot(Long candidateId) {
        ProfileCompletenessEnrichmentReader reader = enrichmentReaderProvider.getIfAvailable();
        if (reader == null) {
            return new ProfileCompletenessEnrichmentSnapshot(false, false, false);
        }
        return reader.findByCandidateId(candidateId)
                .orElse(new ProfileCompletenessEnrichmentSnapshot(false, false, false));
    }

    private List<JobRecommendationItem> toJobItems(List<ScoredJobRecommendation> scored) {
        return scored.stream()
                .map(
                        item ->
                                new JobRecommendationItem(
                                        item.job().getId(),
                                        item.job().getTitle(),
                                        item.job().getCompanyName(),
                                        item.job().getLocation(),
                                        item.compositeScore(),
                                        item.explanationSummary(),
                                        item.scoreBreakdown()))
                .toList();
    }

    private List<CandidateRecommendationItem> toCandidateItems(
            List<ScoredCandidateRecommendation> scored) {
        return scored.stream()
                .map(
                        item ->
                                new CandidateRecommendationItem(
                                        item.candidate().getId(),
                                        item.candidate().getFirstName()
                                                + " "
                                                + item.candidate().getLastName(),
                                        item.candidate().getHeadline(),
                                        item.fitScore(),
                                        item.explanationSummary(),
                                        item.strengths(),
                                        item.missingSkills()))
                .toList();
    }

    private record ScoredJobRecommendation(
            Job job, int compositeScore, String explanationSummary, CompactScoreBreakdown scoreBreakdown) {}

    private record ScoredCandidateRecommendation(
            Candidate candidate,
            int fitScore,
            String explanationSummary,
            List<String> strengths,
            List<String> missingSkills) {}
}
