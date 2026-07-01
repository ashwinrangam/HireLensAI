package com.hirelens.jobs.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({JobIngestionProperties.class, JobSearchProperties.class})
public class JobsModuleConfig {}
