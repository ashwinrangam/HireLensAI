package com.hirelens.integration.ats.repository;

import com.hirelens.integration.ats.entity.AtsSyncJobEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtsSyncJobRepository extends JpaRepository<AtsSyncJobEntity, Long> {}
