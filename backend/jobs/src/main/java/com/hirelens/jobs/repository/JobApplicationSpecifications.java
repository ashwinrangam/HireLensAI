package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.ApplicationStatus;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class JobApplicationSpecifications {

    private JobApplicationSpecifications() {}

    public static Specification<JobApplication> forEmployer(
            Long employerId,
            Long jobId,
            ApplicationStatus status,
            PipelineStage stage,
            BigDecimal minMatchScore) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("employerId"), employerId));
            if (jobId != null) {
                predicates.add(cb.equal(root.get("job").get("id"), jobId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (stage != null) {
                predicates.add(cb.equal(root.get("stage"), stage));
            }
            if (minMatchScore != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("matchScore"), minMatchScore));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
