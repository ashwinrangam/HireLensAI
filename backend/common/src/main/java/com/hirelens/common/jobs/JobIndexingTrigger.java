package com.hirelens.common.jobs;

/** Fired after a job is saved or updated; indexing failures must not affect persistence. */
public interface JobIndexingTrigger {

    void onJobSaved(Long jobId);
}
