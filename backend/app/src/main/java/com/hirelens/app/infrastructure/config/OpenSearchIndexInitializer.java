package com.hirelens.app.infrastructure.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Profile("docker")
public class OpenSearchIndexInitializer {

    private static final Logger log = LoggerFactory.getLogger(OpenSearchIndexInitializer.class);

    private final RestClient openSearchRestClient;
    private final InfrastructureProperties properties;

    public OpenSearchIndexInitializer(
            RestClient openSearchRestClient, InfrastructureProperties properties) {
        this.openSearchRestClient = openSearchRestClient;
        this.properties = properties;
    }

    @PostConstruct
    public void ensureSearchIndex() {
        String index = properties.getOpensearch().getIndex();
        try {
            openSearchRestClient.head().uri("/" + index).retrieve().toBodilessEntity();
            log.info("OpenSearch index already exists: {}", index);
        } catch (Exception notFound) {
            try {
                openSearchRestClient.put().uri("/" + index).retrieve().toBodilessEntity();
                log.info("Created OpenSearch index: {}", index);
            } catch (Exception ex) {
                log.warn(
                        "Could not create OpenSearch index {} during startup: {}",
                        index,
                        ex.getMessage());
            }
        }
    }
}
