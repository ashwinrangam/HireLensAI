package com.hirelens.app.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(
        basePackages = {
            "com.hirelens.auth.repository",
            "com.hirelens.candidate.repository",
            "com.hirelens.employer.repository",
            "com.hirelens.jobs.repository",
            "com.hirelens.ai.repository",
            "com.hirelens.search.repository",
            "com.hirelens.search.matching.explanation.repository",
            "com.hirelens.integration.ats.repository"
        })
@EntityScan(
        basePackages = {
            "com.hirelens.auth.entity",
            "com.hirelens.candidate.entity",
            "com.hirelens.employer.entity",
            "com.hirelens.jobs.entity",
            "com.hirelens.ai.entity",
            "com.hirelens.search.entity",
            "com.hirelens.search.matching.explanation.entity",
            "com.hirelens.integration.ats.entity"
        })
public class DomainJpaConfig {}
