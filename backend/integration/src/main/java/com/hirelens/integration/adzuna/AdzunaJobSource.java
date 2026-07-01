package com.hirelens.integration.adzuna;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.jobs.config.JobIngestionProperties;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.ingestion.AdzunaJobPayload;
import com.hirelens.jobs.ingestion.JobExternalSource;
import com.hirelens.jobs.ingestion.JobNormalizationMapper;
import com.hirelens.jobs.ingestion.NormalizedJobRecord;
import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class AdzunaJobSource implements JobExternalSource {

    private static final Logger log = LoggerFactory.getLogger(AdzunaJobSource.class);

    private final JobIngestionProperties properties;
    private final JobNormalizationMapper normalizationMapper;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public AdzunaJobSource(
            JobIngestionProperties properties,
            JobNormalizationMapper normalizationMapper,
            ObjectMapper objectMapper) {
        this.properties = properties;
        this.normalizationMapper = normalizationMapper;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create();
    }

    @Override
    public JobSourceType sourceType() {
        return JobSourceType.ADZUNA;
    }

    @Override
    public List<NormalizedJobRecord> fetchJobs() {
        if (!properties.getAdzuna().isEnabled()) {
            log.info("Adzuna ingestion disabled");
            return List.of();
        }

        List<AdzunaJobPayload> payloads =
                properties.getAdzuna().hasCredentials()
                        ? fetchFromApi()
                        : fetchPlaceholderJobs();

        return payloads.stream().map(normalizationMapper::fromAdzunaPayload).toList();
    }

    private List<AdzunaJobPayload> fetchFromApi() {
        JobIngestionProperties.Adzuna adzuna = properties.getAdzuna();
        URI uri =
                UriComponentsBuilder.fromUriString(adzuna.getBaseUrl())
                        .pathSegment("jobs", adzuna.getCountry(), "search", "1")
                        .queryParam("app_id", adzuna.getAppId())
                        .queryParam("app_key", adzuna.getAppKey())
                        .queryParam("results_per_page", adzuna.getMaxResults())
                        .queryParam("what", adzuna.getQuery())
                        .build(true)
                        .toUri();

        try {
            String body = restClient.get().uri(uri).retrieve().body(String.class);
            return parseResponse(body);
        } catch (Exception ex) {
            log.warn("Adzuna API fetch failed, falling back to placeholder jobs: {}", ex.getMessage());
            return fetchPlaceholderJobs();
        }
    }

    private List<AdzunaJobPayload> parseResponse(String body) throws Exception {
        JsonNode root = objectMapper.readTree(body);
        JsonNode results = root.path("results");
        List<AdzunaJobPayload> payloads = new ArrayList<>();
        if (!results.isArray()) {
            return payloads;
        }
        for (JsonNode node : results) {
            payloads.add(
                    new AdzunaJobPayload(
                            node.path("id").asText(),
                            node.path("title").asText(null),
                            node.path("company").path("display_name").asText(null),
                            node.path("location").path("display_name").asText(null),
                            node.path("description").asText(null),
                            parseDecimal(node.path("salary_min")),
                            parseDecimal(node.path("salary_max")),
                            node.path("salary_currency").asText("USD"),
                            List.of(),
                            node.path("contract_type").asText(null),
                            node.path("redirect_url").asText(null)));
        }
        return payloads;
    }

    private List<AdzunaJobPayload> fetchPlaceholderJobs() {
        log.info("Using Adzuna placeholder jobs because credentials are not configured");
        return List.of(
                new AdzunaJobPayload(
                        "adzuna-placeholder-1",
                        "Senior Java Engineer",
                        "Acme Hiring",
                        "Remote",
                        "Build backend services with Spring Boot and PostgreSQL.",
                        new BigDecimal("120000"),
                        new BigDecimal("150000"),
                        "USD",
                        List.of("Java", "Spring Boot"),
                        "full_time",
                        "https://example.com/jobs/adzuna-placeholder-1"),
                new AdzunaJobPayload(
                        "adzuna-placeholder-2",
                        "Platform Engineer",
                        "CloudWorks",
                        "Austin, TX",
                        "Hybrid role supporting cloud platform reliability.",
                        new BigDecimal("110000"),
                        new BigDecimal("140000"),
                        "USD",
                        List.of("Kubernetes", "AWS"),
                        "full_time",
                        "https://example.com/jobs/adzuna-placeholder-2"));
    }

    private BigDecimal parseDecimal(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        return new BigDecimal(node.asText());
    }
}
