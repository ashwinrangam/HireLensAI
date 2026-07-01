package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.JobIngestionRun;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobIngestionRunRepository extends JpaRepository<JobIngestionRun, Long> {}
