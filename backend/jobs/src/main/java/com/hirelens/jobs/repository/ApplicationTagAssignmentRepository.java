package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.ApplicationTag;
import com.hirelens.jobs.entity.ApplicationTagAssignment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationTagAssignmentRepository
        extends JpaRepository<ApplicationTagAssignment, Long> {

    boolean existsByApplication_IdAndEmployerIdAndTag(
            Long applicationId, Long employerId, ApplicationTag tag);

    Optional<ApplicationTagAssignment> findByIdAndApplication_IdAndEmployerId(
            Long id, Long applicationId, Long employerId);
}
