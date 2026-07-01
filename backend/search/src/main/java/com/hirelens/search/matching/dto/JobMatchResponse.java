package com.hirelens.search.matching.dto;

import com.hirelens.jobs.dto.JobResponse;

public record JobMatchResponse(JobResponse job, MatchBreakdown match) {}
