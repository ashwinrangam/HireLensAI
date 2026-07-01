package com.hirelens.jobs.dto;

import com.hirelens.common.model.PagedResponse;
import com.hirelens.jobs.entity.JobStatus;

public record EmployerJobListResponse(PagedResponse<JobResponse> jobs, JobStatus statusFilter) {}
