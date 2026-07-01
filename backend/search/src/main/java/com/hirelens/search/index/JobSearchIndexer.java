package com.hirelens.search.index;

import com.hirelens.jobs.entity.Job;

public interface JobSearchIndexer {

    void indexJob(Job job);
}
