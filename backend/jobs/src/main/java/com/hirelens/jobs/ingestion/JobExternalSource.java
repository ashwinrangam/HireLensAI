package com.hirelens.jobs.ingestion;

import com.hirelens.jobs.entity.JobSourceType;
import java.util.List;

public interface JobExternalSource {

    JobSourceType sourceType();

    List<NormalizedJobRecord> fetchJobs();
}
