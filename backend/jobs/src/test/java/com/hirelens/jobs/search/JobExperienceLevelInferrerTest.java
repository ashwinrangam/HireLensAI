package com.hirelens.jobs.search;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.Job;
import org.junit.jupiter.api.Test;

class JobExperienceLevelInferrerTest {

    @Test
    void infersSeniorFromTitle() {
        Job job = new Job();
        job.setTitle("Senior Backend Engineer");
        job.setDescription("Build APIs");

        assertThat(JobExperienceLevelInferrer.infer(job)).isEqualTo(ExperienceLevel.SENIOR);
    }

    @Test
    void infersEntryFromDescription() {
        Job job = new Job();
        job.setTitle("Software Engineer");
        job.setDescription("Great opportunity for a junior developer");

        assertThat(JobExperienceLevelInferrer.infer(job)).isEqualTo(ExperienceLevel.ENTRY);
    }

    @Test
    void matchesFilterUsingInferredLevel() {
        Job job = new Job();
        job.setTitle("Lead Platform Engineer");

        assertThat(JobExperienceLevelInferrer.matchesFilter(job, ExperienceLevel.LEAD)).isTrue();
        assertThat(JobExperienceLevelInferrer.matchesFilter(job, ExperienceLevel.ENTRY)).isFalse();
    }
}
