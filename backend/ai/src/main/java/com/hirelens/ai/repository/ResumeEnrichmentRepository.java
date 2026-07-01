package com.hirelens.ai.repository;

import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.ResumeEnrichment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeEnrichmentRepository extends JpaRepository<ResumeEnrichment, Long> {

    Optional<ResumeEnrichment> findByResumeId(Long resumeId);

    List<ResumeEnrichment> findByCandidateId(Long candidateId);

    Optional<ResumeEnrichment> findByResumeIdAndStatus(Long resumeId, EnrichmentStatus status);
}
