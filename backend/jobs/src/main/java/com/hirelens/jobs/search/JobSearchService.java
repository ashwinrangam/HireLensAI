package com.hirelens.jobs.search;

import com.hirelens.jobs.dto.search.JobDetailResponse;
import com.hirelens.jobs.dto.search.JobSearchResponse;
import com.hirelens.jobs.dto.search.JobSearchResultItem;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import java.util.List;

public interface JobSearchService {

    JobSearchResponse keywordSearch(JobSearchFilterCriteria criteria);

    JobSearchResponse semanticSearch(JobSearchFilterCriteria criteria);

    JobDetailResponse getJobDetail(Long jobId);

    default boolean isActive(Job job) {
        return job.getStatus() == JobStatus.ACTIVE;
    }

    record ScoredJob(Job job, double score) {}

    static JobSearchResponse toPagedResponse(
            List<ScoredJob> scoredJobs, int page, int size, JobSearchResultMapper mapper) {
        long total = scoredJobs.size();
        int fromIndex = Math.min(page * size, scoredJobs.size());
        int toIndex = Math.min(fromIndex + size, scoredJobs.size());
        List<JobSearchResultItem> pageItems =
                scoredJobs.subList(fromIndex, toIndex).stream()
                        .map(item -> mapper.toResultItem(item.job()))
                        .toList();
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) total / size);
        return new JobSearchResponse(pageItems, page, size, total, totalPages);
    }
}
