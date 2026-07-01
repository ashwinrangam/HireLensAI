package com.hirelens.search.job;

import com.hirelens.jobs.dto.search.JobSearchResponse;
import com.hirelens.jobs.dto.search.JobSearchSort;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.jobs.search.JobExperienceLevelInferrer;
import com.hirelens.jobs.search.JobSearchFilterCriteria;
import com.hirelens.jobs.search.JobSearchResultMapper;
import com.hirelens.jobs.search.JobSearchService;
import com.hirelens.search.embedding.EmbeddingProvider;
import com.hirelens.search.embedding.model.EmbeddingResult;
import com.hirelens.search.entity.JobEmbedding;
import com.hirelens.search.repository.JobEmbeddingRepository;
import com.hirelens.search.util.CosineSimilarityUtil;
import com.hirelens.search.util.EmbeddingVectorUtil;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class JobSearchDbFallback {

    private final JobRepository jobRepository;
    private final JobEmbeddingRepository jobEmbeddingRepository;
    private final JobSearchResultMapper resultMapper;

    public JobSearchDbFallback(
            JobRepository jobRepository,
            JobEmbeddingRepository jobEmbeddingRepository,
            JobSearchResultMapper resultMapper) {
        this.jobRepository = jobRepository;
        this.jobEmbeddingRepository = jobEmbeddingRepository;
        this.resultMapper = resultMapper;
    }

    public JobSearchResponse keywordSearch(JobSearchFilterCriteria criteria) {
        List<Job> jobs = jobRepository.findAll(buildSpecification(criteria, false));
        jobs = applyExperienceFilter(jobs, criteria.experienceLevel());
        List<JobSearchService.ScoredJob> scored =
                jobs.stream()
                        .map(job -> new JobSearchService.ScoredJob(job, scoreKeyword(job, criteria.keyword())))
                        .filter(item -> criteria.keyword() == null || item.score() > 0)
                        .sorted(resolveComparator(criteria))
                        .toList();
        return JobSearchService.toPagedResponse(scored, criteria.page(), criteria.size(), resultMapper);
    }

    public JobSearchResponse semanticSearch(JobSearchFilterCriteria criteria, EmbeddingProvider embeddingProvider) {
        List<Job> jobs = jobRepository.findAll(buildSpecification(criteria, true));
        jobs = applyExperienceFilter(jobs, criteria.experienceLevel());
        if (jobs.isEmpty()) {
            return emptyResponse(criteria);
        }

        EmbeddingResult queryEmbedding = embeddingProvider.generateEmbedding(criteria.semanticQuery());
        float[] queryVector = queryEmbedding.vector();
        Map<Long, JobEmbedding> embeddings = loadEmbeddings(jobs);

        List<JobSearchService.ScoredJob> scored = new ArrayList<>();
        for (Job job : jobs) {
            JobEmbedding embedding = embeddings.get(job.getId());
            double score;
            if (embedding != null && embedding.getEmbeddingVector() != null && !embedding.getEmbeddingVector().isBlank()) {
                float[] jobVector = EmbeddingVectorUtil.deserialize(embedding.getEmbeddingVector());
                score = CosineSimilarityUtil.cosineSimilarity(queryVector, jobVector);
            } else {
                score = scoreTextOverlap(job, criteria.semanticQuery());
            }
            scored.add(new JobSearchService.ScoredJob(job, score));
        }

        scored.sort(resolveComparator(criteria));
        return JobSearchService.toPagedResponse(scored, criteria.page(), criteria.size(), resultMapper);
    }

    private Specification<Job> buildSpecification(JobSearchFilterCriteria criteria, boolean semantic) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.equal(root.get("status"), JobStatus.ACTIVE));

            if (criteria.location() != null && !criteria.location().isBlank()) {
                predicates.add(
                        builder.like(
                                builder.lower(root.get("location")),
                                "%" + criteria.location().toLowerCase(Locale.ROOT) + "%"));
            }
            if (criteria.remoteStatus() != null) {
                predicates.add(builder.equal(root.get("remoteStatus"), criteria.remoteStatus()));
            }
            if (criteria.employmentType() != null) {
                predicates.add(builder.equal(root.get("employmentType"), criteria.employmentType()));
            }
            if (criteria.company() != null && !criteria.company().isBlank()) {
                predicates.add(
                        builder.like(
                                builder.lower(root.get("companyName")),
                                "%" + criteria.company().toLowerCase(Locale.ROOT) + "%"));
            }
            if (criteria.postedAfter() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("postedAt"), criteria.postedAfter()));
            }
            if (criteria.postedBefore() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("postedAt"), criteria.postedBefore()));
            }
            if (criteria.salaryMin() != null) {
                predicates.add(
                        builder.or(
                                builder.greaterThanOrEqualTo(root.get("salaryMax"), criteria.salaryMin()),
                                builder.and(
                                        builder.isNull(root.get("salaryMax")),
                                        builder.greaterThanOrEqualTo(root.get("salaryMin"), criteria.salaryMin()))));
            }
            if (criteria.salaryMax() != null) {
                predicates.add(
                        builder.or(
                                builder.lessThanOrEqualTo(root.get("salaryMin"), criteria.salaryMax()),
                                builder.and(
                                        builder.isNull(root.get("salaryMin")),
                                        builder.lessThanOrEqualTo(root.get("salaryMax"), criteria.salaryMax()))));
            }
            if (!criteria.skills().isEmpty()) {
                Join<Job, String> skillsJoin = root.join("skills", JoinType.LEFT);
                List<Predicate> skillPredicates = new ArrayList<>();
                for (String skill : criteria.skills()) {
                    skillPredicates.add(
                            builder.equal(builder.lower(skillsJoin), skill.toLowerCase(Locale.ROOT)));
                }
                predicates.add(builder.or(skillPredicates.toArray(Predicate[]::new)));
                query.distinct(true);
            }

            String keyword = semantic ? null : criteria.keyword();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.toLowerCase(Locale.ROOT) + "%";
                Join<Job, String> skillsJoin = root.join("skills", JoinType.LEFT);
                predicates.add(
                        builder.or(
                                builder.like(builder.lower(root.get("title")), pattern),
                                builder.like(builder.lower(root.get("companyName")), pattern),
                                builder.like(builder.lower(root.get("description")), pattern),
                                builder.like(builder.lower(root.get("location")), pattern),
                                builder.like(builder.lower(skillsJoin), pattern)));
                query.distinct(true);
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private List<Job> applyExperienceFilter(List<Job> jobs, ExperienceLevel experienceLevel) {
        if (experienceLevel == null) {
            return jobs;
        }
        return jobs.stream()
                .filter(job -> JobExperienceLevelInferrer.matchesFilter(job, experienceLevel))
                .toList();
    }

    private double scoreKeyword(Job job, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return 1.0;
        }
        String needle = keyword.toLowerCase(Locale.ROOT);
        double score = 0.0;
        if (contains(job.getTitle(), needle)) {
            score += 5.0;
        }
        if (contains(job.getCompanyName(), needle)) {
            score += 3.0;
        }
        if (job.getSkills() != null
                && job.getSkills().stream().anyMatch(skill -> contains(skill, needle))) {
            score += 2.5;
        }
        if (contains(job.getLocation(), needle)) {
            score += 1.5;
        }
        if (contains(job.getDescription(), needle)) {
            score += 1.0;
        }
        return score;
    }

    private double scoreTextOverlap(Job job, String query) {
        if (query == null || query.isBlank()) {
            return 0.0;
        }
        String haystack =
                ((job.getTitle() == null ? "" : job.getTitle())
                                + " "
                                + (job.getDescription() == null ? "" : job.getDescription())
                                + " "
                                + (job.getSkills() == null ? "" : String.join(" ", job.getSkills())))
                        .toLowerCase(Locale.ROOT);
        String[] tokens = query.toLowerCase(Locale.ROOT).split("\\s+");
        int matches = 0;
        for (String token : tokens) {
            if (!token.isBlank() && haystack.contains(token)) {
                matches++;
            }
        }
        return tokens.length == 0 ? 0.0 : (double) matches / tokens.length;
    }

    private Comparator<JobSearchService.ScoredJob> resolveComparator(JobSearchFilterCriteria criteria) {
        if (criteria.resolvedSort() == JobSearchSort.POSTED_DATE) {
            return Comparator.comparing(
                            (JobSearchService.ScoredJob item) -> item.job().getPostedAt(),
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .reversed();
        }
        return Comparator.comparingDouble(JobSearchService.ScoredJob::score).reversed();
    }

    private Map<Long, JobEmbedding> loadEmbeddings(List<Job> jobs) {
        List<Long> jobIds = jobs.stream().map(Job::getId).toList();
        Map<Long, JobEmbedding> embeddings = new HashMap<>();
        jobEmbeddingRepository.findByJobIdIn(jobIds).forEach(item -> embeddings.put(item.getJobId(), item));
        return embeddings;
    }

    private JobSearchResponse emptyResponse(JobSearchFilterCriteria criteria) {
        return new JobSearchResponse(List.of(), criteria.page(), criteria.size(), 0, 0);
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
