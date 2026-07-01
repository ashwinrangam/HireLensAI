package com.hirelens.search.matching;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.search.entity.CandidateEmbedding;
import com.hirelens.search.entity.JobEmbedding;
import com.hirelens.common.exception.MissingCandidateEmbeddingException;
import com.hirelens.search.matching.dto.CandidateJobMatchesResponse;
import com.hirelens.search.matching.dto.JobMatchResponse;
import com.hirelens.search.matching.dto.JobSimilarityResponse;
import com.hirelens.search.matching.dto.MatchBreakdown;
import com.hirelens.search.repository.CandidateEmbeddingRepository;
import com.hirelens.search.repository.JobEmbeddingRepository;
import com.hirelens.search.util.CosineSimilarityUtil;
import com.hirelens.search.util.EmbeddingVectorUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateJobSimilarityService {

    private static final Logger log = LoggerFactory.getLogger(CandidateJobSimilarityService.class);

    private static final String MISSING_EMBEDDING_MESSAGE =
            "Complete your profile and upload a resume to enable AI job matching.";

    private final CandidateEmbeddingRepository candidateEmbeddingRepository;
    private final JobEmbeddingRepository jobEmbeddingRepository;
    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final CandidateJobMatchMetrics metrics;

    public CandidateJobSimilarityService(
            CandidateEmbeddingRepository candidateEmbeddingRepository,
            JobEmbeddingRepository jobEmbeddingRepository,
            JobRepository jobRepository,
            CandidateRepository candidateRepository,
            CandidateJobMatchMetrics metrics) {
        this.candidateEmbeddingRepository = candidateEmbeddingRepository;
        this.jobEmbeddingRepository = jobEmbeddingRepository;
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
        this.metrics = metrics;
    }

    @Transactional(readOnly = true)
    public CandidateJobMatchesResponse findTopMatchesWithFallback(
            Long candidateId, JobMatchFilter filter, int limit) {
        long startedAt = System.nanoTime();
        try {
            CandidateEmbedding candidateEmbedding =
                    candidateEmbeddingRepository.findByCandidateId(candidateId).orElse(null);
            if (candidateEmbedding == null || candidateEmbedding.getEmbeddingVector().isBlank()) {
                List<JobMatchResponse> fallback = buildSkillFallbackRecommendations(candidateId, filter, limit);
                return new CandidateJobMatchesResponse(
                        List.of(), false, MISSING_EMBEDDING_MESSAGE, fallback);
            }

            float[] candidateVector =
                    EmbeddingVectorUtil.deserialize(candidateEmbedding.getEmbeddingVector());
            List<JobMatchResponse> matches = rankJobs(candidateVector, filter, limit);
            log.info(
                    "Vector job match completed candidateId={} matchCount={} filtersApplied={}",
                    candidateId,
                    matches.size(),
                    filter.hasFilters());
            return CandidateJobMatchesResponse.withMatches(matches);
        } finally {
            metrics.recordRequest(System.nanoTime() - startedAt);
        }
    }

    @Transactional(readOnly = true)
    public JobSimilarityResponse compareWithJobs(Long candidateId, List<Long> jobIds) {
        long startedAt = System.nanoTime();
        try {
            CandidateEmbedding candidateEmbedding =
                    candidateEmbeddingRepository
                            .findByCandidateId(candidateId)
                            .orElseThrow(
                                    () ->
                                            new MissingCandidateEmbeddingException(
                                                    MISSING_EMBEDDING_MESSAGE));

            float[] candidateVector =
                    EmbeddingVectorUtil.deserialize(candidateEmbedding.getEmbeddingVector());
            Map<Long, JobEmbedding> embeddingsByJobId = loadEmbeddings(jobIds);
            List<Job> jobs = jobRepository.findAllById(jobIds);

            List<JobMatchResponse> matches = new ArrayList<>();
            for (Job job : jobs) {
                JobEmbedding jobEmbedding = embeddingsByJobId.get(job.getId());
                if (jobEmbedding == null) {
                    log.debug("Skipping job without embedding jobId={}", job.getId());
                    continue;
                }
                int score = scoreJob(candidateVector, jobEmbedding);
                matches.add(toMatchResponse(job, score));
            }

            matches.sort(
                    Comparator.comparingInt((JobMatchResponse item) -> item.match().overallScore())
                            .reversed());

            log.info(
                    "Job similarity comparison completed candidateId={} requestedJobs={} scoredJobs={}",
                    candidateId,
                    jobIds.size(),
                    matches.size());
            return new JobSimilarityResponse(candidateId, matches);
        } finally {
            metrics.recordRequest(System.nanoTime() - startedAt);
        }
    }

    private List<JobMatchResponse> rankJobs(float[] candidateVector, JobMatchFilter filter, int limit) {
        return searchViaDatabase(candidateVector, filter, limit);
    }

    private List<JobMatchResponse> searchViaDatabase(
            float[] candidateVector, JobMatchFilter filter, int limit) {
        List<Job> activeJobs = jobRepository.findByStatus(JobStatus.ACTIVE);
        List<Job> filteredJobs = activeJobs.stream().filter(job -> passesFilter(job, filter)).toList();
        if (filteredJobs.isEmpty()) {
            return List.of();
        }

        Map<Long, JobEmbedding> embeddingsByJobId =
                loadEmbeddings(filteredJobs.stream().map(Job::getId).toList());

        return filteredJobs.stream()
                .map(
                        job -> {
                            JobEmbedding embedding = embeddingsByJobId.get(job.getId());
                            if (embedding == null) {
                                return null;
                            }
                            return toMatchResponse(job, scoreJob(candidateVector, embedding));
                        })
                .filter(Objects::nonNull)
                .sorted(
                        Comparator.comparingInt((JobMatchResponse item) -> item.match().overallScore())
                                .reversed())
                .limit(Math.max(1, limit))
                .toList();
    }

    private List<JobMatchResponse> buildSkillFallbackRecommendations(
            Long candidateId, JobMatchFilter filter, int limit) {
        Candidate candidate = candidateRepository.findById(candidateId).orElse(null);
        if (candidate == null || candidate.getSkills().isEmpty()) {
            return List.of();
        }

        Set<String> candidateSkills =
                candidate.getSkills().stream()
                        .map(skill -> skill.toLowerCase(Locale.ROOT))
                        .collect(Collectors.toSet());

        JobMatchFilter skillFilter =
                new JobMatchFilter(
                        filter.location(),
                        filter.remote(),
                        filter.salaryMin(),
                        candidate.getSkills(),
                        filter.experienceLevel());

        return jobRepository.findByStatus(JobStatus.ACTIVE).stream()
                .filter(job -> passesFilter(job, skillFilter))
                .filter(job -> overlapsSkills(job, candidateSkills))
                .limit(Math.max(1, limit))
                .map(job -> toMatchResponse(job, 0))
                .toList();
    }

    private boolean overlapsSkills(Job job, Set<String> candidateSkills) {
        if (job.getSkills() == null || job.getSkills().isEmpty()) {
            return false;
        }
        return job.getSkills().stream()
                .map(skill -> skill.toLowerCase(Locale.ROOT))
                .anyMatch(candidateSkills::contains);
    }

    private Map<Long, JobEmbedding> loadEmbeddings(List<Long> jobIds) {
        if (jobIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, JobEmbedding> embeddings = new HashMap<>();
        jobEmbeddingRepository.findByJobIdIn(jobIds).forEach(item -> embeddings.put(item.getJobId(), item));
        return embeddings;
    }

    private int scoreJob(float[] candidateVector, JobEmbedding jobEmbedding) {
        float[] jobVector = EmbeddingVectorUtil.deserialize(jobEmbedding.getEmbeddingVector());
        double cosine = CosineSimilarityUtil.cosineSimilarity(candidateVector, jobVector);
        return CosineSimilarityUtil.normalizeToPercentage(cosine);
    }

    private JobMatchResponse toMatchResponse(Job job, int score) {
        return new JobMatchResponse(JobResponse.from(job), MatchBreakdown.fromOverallScore(score));
    }

    public static boolean passesFilter(Job job, JobMatchFilter filter) {
        if (filter.location() != null && !filter.location().isBlank()) {
            String jobLocation = job.getLocation();
            if (jobLocation == null
                    || !jobLocation.toLowerCase(Locale.ROOT)
                            .contains(filter.location().toLowerCase(Locale.ROOT))) {
                return false;
            }
        }
        if (filter.remote() != null && job.getRemoteStatus() != filter.remote()) {
            return false;
        }
        if (filter.salaryMin() != null && !meetsSalaryMinimum(job, filter.salaryMin())) {
            return false;
        }
        if (filter.skills() != null && !filter.skills().isEmpty() && !jobHasSkills(job, filter.skills())) {
            return false;
        }
        if (filter.experienceLevel() != null && !filter.experienceLevel().isBlank()) {
            String needle = filter.experienceLevel().toLowerCase(Locale.ROOT);
            String title = job.getTitle() == null ? "" : job.getTitle().toLowerCase(Locale.ROOT);
            String description =
                    job.getDescription() == null ? "" : job.getDescription().toLowerCase(Locale.ROOT);
            if (!title.contains(needle) && !description.contains(needle)) {
                return false;
            }
        }
        return true;
    }

    private static boolean meetsSalaryMinimum(Job job, BigDecimal salaryMin) {
        if (job.getSalaryMax() != null) {
            return job.getSalaryMax().compareTo(salaryMin) >= 0;
        }
        if (job.getSalaryMin() != null) {
            return job.getSalaryMin().compareTo(salaryMin) >= 0;
        }
        return true;
    }

    private static boolean jobHasSkills(Job job, List<String> requiredSkills) {
        if (job.getSkills() == null || job.getSkills().isEmpty()) {
            return false;
        }
        Set<String> normalizedJobSkills =
                job.getSkills().stream()
                        .map(skill -> skill.toLowerCase(Locale.ROOT))
                        .collect(Collectors.toSet());
        return requiredSkills.stream()
                .map(skill -> skill.toLowerCase(Locale.ROOT))
                .anyMatch(normalizedJobSkills::contains);
    }
}
