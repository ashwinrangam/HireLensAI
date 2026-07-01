package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    List<Job> findByCompanyId(Long companyId);

    Page<Job> findByEmployerId(Long employerId, Pageable pageable);

    Page<Job> findByEmployerIdAndStatus(Long employerId, JobStatus status, Pageable pageable);

    Optional<Job> findByIdAndEmployerId(Long id, Long employerId);

    List<Job> findByStatus(JobStatus status);

    @EntityGraph(attributePaths = {"skills", "company"})
    Optional<Job> findBySourceTypeAndExternalSourceId(
            JobSourceType sourceType, String externalSourceId);

    @EntityGraph(attributePaths = {"skills", "company"})
    Optional<Job> findByApplyUrlIgnoreCase(String applyUrl);

    @EntityGraph(attributePaths = {"skills", "company"})
    Optional<Job> findByCompanyIdAndTitleIgnoreCaseAndLocationIgnoreCase(
            Long companyId, String title, String location);
}
