package com.hirelens.jobs.ingestion;

import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.repository.JobRepository;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class JobDeduplicationService {

    private final JobRepository jobRepository;

    public JobDeduplicationService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public Optional<Job> findExistingJob(NormalizedJobRecord record, Long companyId) {
        if (record.externalSourceId() != null && !record.externalSourceId().isBlank()) {
            Optional<Job> byExternalId =
                    jobRepository.findBySourceTypeAndExternalSourceId(
                            record.sourceType(), record.externalSourceId());
            if (byExternalId.isPresent()) {
                return byExternalId;
            }
        }

        if (record.applyUrl() != null && !record.applyUrl().isBlank()) {
            Optional<Job> byApplyUrl =
                    jobRepository.findByApplyUrlIgnoreCase(record.applyUrl().trim());
            if (byApplyUrl.isPresent()) {
                return byApplyUrl;
            }
        }

        if (companyId != null
                && record.title() != null
                && record.location() != null
                && !record.location().isBlank()) {
            return jobRepository.findByCompanyIdAndTitleIgnoreCaseAndLocationIgnoreCase(
                    companyId,
                    normalize(record.title()),
                    normalize(record.location()));
        }

        return Optional.empty();
    }

    public boolean isUnchanged(Job existing, NormalizedJobRecord record, Long companyId) {
        return Objects.equals(existing.getTitle(), trim(record.title()))
                && Objects.equals(trim(existing.getLocation()), trim(record.location()))
                && Objects.equals(trim(existing.getDescription()), trim(record.description()))
                && Objects.equals(trim(existing.getApplyUrl()), trim(record.applyUrl()))
                && Objects.equals(existing.getCompany().getId(), companyId)
                && Objects.equals(existing.getStatus(), record.status())
                && Objects.equals(existing.getRemoteStatus(), record.remoteStatus())
                && Objects.equals(existing.getEmploymentType(), record.employmentType())
                && decimalEquals(existing.getSalaryMin(), record.salaryMin())
                && decimalEquals(existing.getSalaryMax(), record.salaryMax())
                && Objects.equals(existing.getSalaryCurrency(), record.salaryCurrency())
                && skillsEqual(existing.getSkills(), record.skills());
    }

    private boolean decimalEquals(BigDecimal left, BigDecimal right) {
        if (left == null && right == null) {
            return true;
        }
        if (left == null || right == null) {
            return false;
        }
        return left.compareTo(right) == 0;
    }

    private boolean skillsEqual(List<String> existingSkills, List<String> recordSkills) {
        if (recordSkills == null) {
            return true;
        }
        return normalizeSkills(existingSkills).equals(normalizeSkills(recordSkills));
    }

    private Set<String> normalizeSkills(List<String> skills) {
        Set<String> normalized = new HashSet<>();
        if (skills == null) {
            return normalized;
        }
        for (String skill : skills) {
            if (skill != null && !skill.isBlank()) {
                normalized.add(skill.trim().toLowerCase(Locale.ROOT));
            }
        }
        return normalized;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
