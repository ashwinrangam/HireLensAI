package com.hirelens.jobs.ingestion;

import com.hirelens.employer.entity.Company;
import com.hirelens.employer.repository.CompanyRepository;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class JobNormalizationMapper {

    public NormalizedJobRecord toEmployerRecord(
            Long companyId,
            Long employerId,
            String companyName,
            CreateEmployerJobCommand command) {
        return new NormalizedJobRecord(
                JobSourceType.EMPLOYER,
                command.externalSourceId(),
                command.title(),
                companyName,
                companyId,
                employerId,
                command.location(),
                command.description(),
                command.salaryMin(),
                command.salaryMax(),
                command.salaryCurrency(),
                command.skills() != null ? new ArrayList<>(command.skills()) : List.of(),
                command.employmentType(),
                command.remoteStatus(),
                command.applyUrl(),
                command.status() != null ? command.status() : JobStatus.DRAFT);
    }

    public NormalizedJobRecord toManualRecord(CreateManualJobCommand command) {
        return new NormalizedJobRecord(
                JobSourceType.MANUAL,
                command.externalSourceId(),
                command.title(),
                command.companyName(),
                null,
                null,
                command.location(),
                command.description(),
                command.salaryMin(),
                command.salaryMax(),
                command.salaryCurrency(),
                command.skills() != null ? new ArrayList<>(command.skills()) : List.of(),
                command.employmentType(),
                command.remoteStatus(),
                command.applyUrl(),
                command.status() != null ? command.status() : JobStatus.DRAFT);
    }

    public NormalizedJobRecord fromAdzunaPayload(AdzunaJobPayload payload) {
        return new NormalizedJobRecord(
                JobSourceType.ADZUNA,
                payload.id(),
                payload.title(),
                payload.companyName(),
                null,
                null,
                payload.location(),
                payload.description(),
                payload.salaryMin(),
                payload.salaryMax(),
                payload.salaryCurrency(),
                payload.skills() != null ? new ArrayList<>(payload.skills()) : List.of(),
                mapEmploymentType(payload.contractType()),
                mapRemoteStatus(payload.location(), payload.description()),
                payload.applyUrl(),
                JobStatus.ACTIVE);
    }

    public Job applyToEntity(Job job, NormalizedJobRecord record, Company company) {
        job.setCompany(company);
        job.setEmployerId(record.employerId());
        job.setCompanyName(record.companyName() != null ? record.companyName() : company.getName());
        job.setSourceType(record.sourceType());
        job.setExternalSourceId(record.externalSourceId());
        job.setTitle(record.title().trim());
        job.setLocation(trim(record.location()));
        job.setDescription(trim(record.description()));
        job.setSalaryMin(record.salaryMin());
        job.setSalaryMax(record.salaryMax());
        job.setSalaryCurrency(record.salaryCurrency());
        job.setEmploymentType(record.employmentType());
        job.setRemoteStatus(record.remoteStatus());
        job.setApplyUrl(trim(record.applyUrl()));
        job.setStatus(record.status());
        job.setSkills(record.skills() != null ? new ArrayList<>(record.skills()) : new ArrayList<>());
        if (record.status() == JobStatus.ACTIVE && job.getPostedAt() == null) {
            job.setPostedAt(Instant.now());
        }
        return job;
    }

    public Company resolveCompany(NormalizedJobRecord record, CompanyRepository companyRepository) {
        if (record.companyId() != null) {
            return companyRepository
                    .findById(record.companyId())
                    .orElseThrow(() -> new com.hirelens.common.exception.NotFoundException("Company not found"));
        }
        String companyName = record.companyName();
        if (companyName == null || companyName.isBlank()) {
            throw new com.hirelens.common.exception.BusinessException("Company name is required");
        }
        return companyRepository
                .findByNameIgnoreCase(companyName.trim())
                .orElseGet(
                        () -> {
                            Company company = new Company();
                            company.setName(companyName.trim());
                            return companyRepository.save(company);
                        });
    }

    private EmploymentType mapEmploymentType(String contractType) {
        if (contractType == null) {
            return EmploymentType.FULL_TIME;
        }
        return switch (contractType.toLowerCase(Locale.ROOT)) {
            case "part_time", "part-time" -> EmploymentType.PART_TIME;
            case "contract" -> EmploymentType.CONTRACT;
            case "temporary" -> EmploymentType.TEMPORARY;
            case "internship" -> EmploymentType.INTERNSHIP;
            default -> EmploymentType.FULL_TIME;
        };
    }

    private RemoteStatus mapRemoteStatus(String location, String description) {
        String combined = ((location != null ? location : "") + " " + (description != null ? description : ""))
                .toLowerCase(Locale.ROOT);
        if (combined.contains("remote")) {
            return RemoteStatus.REMOTE;
        }
        if (combined.contains("hybrid")) {
            return RemoteStatus.HYBRID;
        }
        if (location != null && !location.isBlank()) {
            return RemoteStatus.ONSITE;
        }
        return RemoteStatus.UNKNOWN;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
