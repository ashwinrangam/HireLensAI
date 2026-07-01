package com.hirelens.candidate.repository;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaAuditing
@EntityScan(basePackages = {"com.hirelens.auth.entity", "com.hirelens.candidate.entity"})
@EnableJpaRepositories(
        basePackages = {"com.hirelens.auth.repository", "com.hirelens.candidate.repository"})
public class CandidateRepositoryTestApplication {}
