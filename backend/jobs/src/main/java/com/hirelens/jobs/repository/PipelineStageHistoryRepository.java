package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.PipelineStageHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PipelineStageHistoryRepository extends JpaRepository<PipelineStageHistory, Long> {

    List<PipelineStageHistory> findByApplicationIdOrderByChangedAtDesc(Long applicationId);
}
