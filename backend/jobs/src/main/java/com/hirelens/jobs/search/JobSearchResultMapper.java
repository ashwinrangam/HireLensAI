package com.hirelens.jobs.search;

import com.hirelens.jobs.dto.search.JobDetailResponse;
import com.hirelens.jobs.dto.search.JobSearchResultItem;
import com.hirelens.jobs.entity.Job;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JobSearchResultMapper {

    public JobSearchResultItem toResultItem(Job job) {
        return new JobSearchResultItem(
                job.getId(),
                job.getTitle(),
                job.getCompanyName(),
                job.getLocation(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getSalaryCurrency(),
                job.getSkills() == null ? List.of() : List.copyOf(job.getSkills()),
                JobExperienceLevelInferrer.infer(job),
                job.getRemoteStatus(),
                job.getPostedAt(),
                job.getSourceType());
    }

    public JobDetailResponse toDetailResponse(Job job) {
        return new JobDetailResponse(
                job.getId(),
                job.getTitle(),
                job.getCompanyName(),
                job.getDescription(),
                job.getLocation(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getSalaryCurrency(),
                job.getSkills() == null ? List.of() : List.copyOf(job.getSkills()),
                JobExperienceLevelInferrer.infer(job),
                job.getRemoteStatus(),
                job.getEmploymentType(),
                job.getPostedAt(),
                job.getSourceType(),
                job.getApplyUrl());
    }
}
