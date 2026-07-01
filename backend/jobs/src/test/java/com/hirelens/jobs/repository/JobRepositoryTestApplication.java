package com.hirelens.jobs.repository;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaAuditing
@EntityScan(
        basePackages = {
            "com.hirelens.auth.entity",
            "com.hirelens.candidate.entity",
            "com.hirelens.employer.entity",
            "com.hirelens.jobs.entity"
        })
@EnableJpaRepositories(
        basePackages = {
            "com.hirelens.auth.repository",
            "com.hirelens.candidate.repository",
            "com.hirelens.employer.repository",
            "com.hirelens.jobs.repository"
        })
public class JobRepositoryTestApplication {}
