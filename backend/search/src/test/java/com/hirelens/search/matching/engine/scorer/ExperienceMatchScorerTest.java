package com.hirelens.search.matching.engine.scorer;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.MatchContext;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ExperienceMatchScorerTest {

    private final ExperienceMatchScorer scorer = new ExperienceMatchScorer();

    @Test
    void scoresHigherWhenExperienceKeywordsOverlapJobDescription() {
        Candidate candidate = new Candidate();
        candidate.setExperienceSummary("Built backend APIs with Java and Spring Boot");
        Job job = new Job();
        job.setTitle("Backend Engineer");
        job.setDescription("We need Java and Spring Boot experience building APIs.");

        var score =
                scorer.score(
                        new MatchContext(
                                candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isGreaterThan(0.0);
        assertThat(score.detail()).contains("overlap");
    }

    @Test
    void returnsZeroWhenCandidateHasNoExperienceSignals() {
        Candidate candidate = new Candidate();
        Job job = new Job();
        job.setTitle("Backend Engineer");
        job.setDescription("Java experience required");

        var score =
                scorer.score(
                        new MatchContext(
                                candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isEqualTo(0.0);
        assertThat(score.detail()).contains("No experience information");
    }
}
