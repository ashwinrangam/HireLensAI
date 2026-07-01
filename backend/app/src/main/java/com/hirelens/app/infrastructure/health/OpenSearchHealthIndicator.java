package com.hirelens.app.infrastructure.health;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.app.infrastructure.config.InfrastructureProperties;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component("openSearch")
@Profile("docker")
public class OpenSearchHealthIndicator implements HealthIndicator {

    private final RestClient openSearchRestClient;
    private final InfrastructureProperties properties;
    private final ObjectMapper objectMapper;

    public OpenSearchHealthIndicator(
            RestClient openSearchRestClient,
            InfrastructureProperties properties,
            ObjectMapper objectMapper) {
        this.openSearchRestClient = openSearchRestClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    public Health health() {
        try {
            String clusterBody =
                    openSearchRestClient
                            .get()
                            .uri("/_cluster/health")
                            .retrieve()
                            .body(String.class);

            JsonNode cluster = objectMapper.readTree(clusterBody);
            String clusterStatus = cluster.path("status").asText("unknown");

            String index = properties.getOpensearch().getIndex();
            boolean indexExists = indexExists(index);

            return Health.up()
                    .withDetail("clusterStatus", clusterStatus)
                    .withDetail("index", index)
                    .withDetail("indexExists", indexExists)
                    .build();
        } catch (Exception ex) {
            return Health.down(ex).withDetail("service", "opensearch").build();
        }
    }

    private boolean indexExists(String index) {
        try {
            openSearchRestClient.head().uri("/" + index).retrieve().toBodilessEntity();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
