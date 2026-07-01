package com.hirelens.search.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
    SearchEmbeddingProperties.class,
    MatchingProperties.class,
    RecommendationProperties.class
})
public class SearchModuleConfig {}
