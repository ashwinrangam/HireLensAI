package com.hirelens.jobs.ingestion;

import com.hirelens.common.exception.BusinessException;
import org.springframework.stereotype.Component;

@Component
public class JobIngestionValidator {

    public void validate(NormalizedJobRecord record) {
        if (record.title() == null || record.title().isBlank()) {
            throw new BusinessException("Job title is required");
        }
        if (record.companyName() == null
                && record.companyId() == null
                && record.sourceType() != com.hirelens.jobs.entity.JobSourceType.EMPLOYER) {
            throw new BusinessException("Job company is required");
        }
        if (record.sourceType() == com.hirelens.jobs.entity.JobSourceType.EMPLOYER
                && record.companyId() == null) {
            throw new BusinessException("Employer job must be linked to a company");
        }
        if (record.status() == com.hirelens.jobs.entity.JobStatus.ACTIVE
                && (record.description() == null || record.description().isBlank())) {
            throw new BusinessException("Active jobs require a description");
        }
    }
}
