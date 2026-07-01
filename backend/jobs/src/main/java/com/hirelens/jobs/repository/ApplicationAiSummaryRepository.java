package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.AiSummaryStatus;
import com.hirelens.jobs.entity.ApplicationAiSummary;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationAiSummaryRepository extends JpaRepository<ApplicationAiSummary, Long> {

    Optional<ApplicationAiSummary> findTopByApplicationIdOrderByVersionDesc(Long applicationId);

    Optional<ApplicationAiSummary> findTopByApplicationIdAndStatusOrderByVersionDesc(
            Long applicationId, AiSummaryStatus status);

    @Query(
            """
            SELECT COALESCE(MAX(s.version), 0) FROM ApplicationAiSummary s
            WHERE s.applicationId = :applicationId
            """)
    int findMaxVersionByApplicationId(@Param("applicationId") Long applicationId);
}
