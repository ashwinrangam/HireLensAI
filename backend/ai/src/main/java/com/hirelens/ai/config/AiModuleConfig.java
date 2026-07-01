package com.hirelens.ai.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AiEnrichmentProperties.class)
public class AiModuleConfig {}
