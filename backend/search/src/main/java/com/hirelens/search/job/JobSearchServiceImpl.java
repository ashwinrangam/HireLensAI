package com.hirelens.search.job;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.jobs.config.JobIngestionProperties;
import com.hirelens.jobs.config.JobSearchProperties;
import com.hirelens.jobs.dto.search.JobDetailResponse;
import com.hirelens.jobs.dto.search.JobSearchResponse;
import com.hirelens.jobs.dto.search.JobSearchSort;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.jobs.search.JobSearchFilterCriteria;
import com.hirelens.jobs.search.JobSearchResultMapper;
import com.hirelens.jobs.search.JobSearchService;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.search.embedding.EmbeddingProvider;
import com.hirelens.search.embedding.model.EmbeddingResult;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
public class JobSearchServiceImpl implements JobSearchService {

    private static final Logger log = LoggerFactory.getLogger(JobSearchServiceImpl.class);

    private final JobRepository jobRepository;
    private final JobSearchDbFallback dbFallback;
    private final JobSearchResultMapper resultMapper;
    private final JobKeywordSearchQueryBuilder keywordQueryBuilder;
    private final JobSemanticSearchQueryBuilder semanticQueryBuilder;
    private final EmbeddingProvider embeddingProvider;
    private final JobIngestionProperties ingestionProperties;
    private final JobSearchProperties searchProperties;
    private final ObjectMapper objectMapper;
    private final Optional<RestClient> openSearchRestClient;

    public JobSearchServiceImpl(
            JobRepository jobRepository,
            JobSearchDbFallback dbFallback,
            JobSearchResultMapper resultMapper,
            JobKeywordSearchQueryBuilder keywordQueryBuilder,
            JobSemanticSearchQueryBuilder semanticQueryBuilder,
            EmbeddingProvider embeddingProvider,
            JobIngestionProperties ingestionProperties,
            JobSearchProperties searchProperties,
            ObjectMapper objectMapper,
            ObjectProvider<RestClient> openSearchRestClientProvider) {
        this.jobRepository = jobRepository;
        this.dbFallback = dbFallback;
        this.resultMapper = resultMapper;
        this.keywordQueryBuilder = keywordQueryBuilder;
        this.semanticQueryBuilder = semanticQueryBuilder;
        this.embeddingProvider = embeddingProvider;
        this.ingestionProperties = ingestionProperties;
        this.searchProperties = searchProperties;
        this.objectMapper = objectMapper;
        this.openSearchRestClient = Optional.ofNullable(openSearchRestClientProvider.getIfAvailable());
    }

    @Override
    @Transactional(readOnly = true)
    public JobSearchResponse keywordSearch(JobSearchFilterCriteria criteria) {
        if (openSearchRestClient.isPresent()) {
            try {
                return searchKeywordViaOpenSearch(criteria, openSearchRestClient.get());
            } catch (Exception ex) {
                log.warn("OpenSearch keyword search failed, falling back to database: {}", ex.getMessage());
            }
        }
        return dbFallback.keywordSearch(criteria);
    }

    @Override
    @Transactional(readOnly = true)
    public JobSearchResponse semanticSearch(JobSearchFilterCriteria criteria) {
        if (openSearchRestClient.isPresent()) {
            try {
                return searchSemanticViaOpenSearch(criteria, openSearchRestClient.get());
            } catch (Exception ex) {
                log.warn("OpenSearch semantic search failed, falling back to database: {}", ex.getMessage());
            }
        }
        return dbFallback.semanticSearch(criteria, embeddingProvider);
    }

    @Override
    @Transactional(readOnly = true)
    public JobDetailResponse getJobDetail(Long jobId) {
        Job job =
                jobRepository
                        .findById(jobId)
                        .filter(this::isActive)
                        .orElseThrow(() -> new NotFoundException("Job not found: " + jobId));
        return resultMapper.toDetailResponse(job);
    }

    private JobSearchResponse searchKeywordViaOpenSearch(
            JobSearchFilterCriteria criteria, RestClient restClient) throws Exception {
        Map<String, Object> body = keywordQueryBuilder.build(criteria);
        JsonNode response = executeSearch(restClient, body);
        return mapOpenSearchResponse(response, criteria);
    }

    private JobSearchResponse searchSemanticViaOpenSearch(
            JobSearchFilterCriteria criteria, RestClient restClient) throws Exception {
        EmbeddingResult embedding = embeddingProvider.generateEmbedding(criteria.semanticQuery());
        Map<String, Object> body =
                semanticQueryBuilder.build(criteria, embedding.vector(), searchProperties.getSemanticKnnCandidates());
        JsonNode response = executeSearch(restClient, body);
        return mapOpenSearchResponse(response, criteria);
    }

    private JsonNode executeSearch(RestClient restClient, Map<String, Object> body) throws Exception {
        String index = ingestionProperties.getJobsIndex();
        String responseBody =
                restClient
                        .post()
                        .uri("/" + index + "/_search")
                        .body(objectMapper.writeValueAsString(body))
                        .retrieve()
                        .body(String.class);
        return objectMapper.readTree(responseBody);
    }

    private JobSearchResponse mapOpenSearchResponse(JsonNode response, JobSearchFilterCriteria criteria) {
        JsonNode hits = response.path("hits");
        long total = hits.path("total").path("value").asLong(0);
        List<JobSearchService.ScoredJob> scoredJobs = new ArrayList<>();

        for (JsonNode hit : hits.path("hits")) {
            long jobId = hit.path("_source").path("jobId").asLong(-1);
            if (jobId < 0) {
                continue;
            }
            jobRepository
                    .findById(jobId)
                    .filter(job -> job.getStatus() == JobStatus.ACTIVE)
                    .ifPresent(
                            job -> scoredJobs.add(new JobSearchService.ScoredJob(job, hit.path("_score").asDouble(0.0))));
        }

        if (criteria.resolvedSort() == JobSearchSort.POSTED_DATE) {
            scoredJobs.sort(
                    Comparator.comparing(
                                    (JobSearchService.ScoredJob item) ->
                                            item.job().getPostedAt(),
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .reversed());
        }

        int fromIndex = Math.min(criteria.page() * criteria.size(), scoredJobs.size());
        int toIndex = Math.min(fromIndex + criteria.size(), scoredJobs.size());
        var pageItems =
                scoredJobs.subList(fromIndex, toIndex).stream()
                        .map(item -> resultMapper.toResultItem(item.job()))
                        .toList();
        int totalPages = criteria.size() == 0 ? 0 : (int) Math.ceil((double) total / criteria.size());
        return new JobSearchResponse(pageItems, criteria.page(), criteria.size(), total, totalPages);
    }
}
