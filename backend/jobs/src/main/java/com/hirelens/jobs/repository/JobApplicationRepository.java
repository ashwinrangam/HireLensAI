package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.JobApplication;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long>, JpaSpecificationExecutor<JobApplication> {

    @Query("SELECT a FROM JobApplication a JOIN FETCH a.job j JOIN FETCH j.company WHERE a.id = :id")
    Optional<JobApplication> findByIdWithJobAndCompany(@Param("id") Long id);

    Optional<JobApplication> findByIdAndEmployerId(Long id, Long employerId);

    List<JobApplication> findByEmployerIdOrderByAppliedAtDesc(Long employerId);

    Optional<JobApplication> findFirstByEmployerIdAndCandidateIdOrderByAppliedAtDesc(
            Long employerId, Long candidateId);
}
