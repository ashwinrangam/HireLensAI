package com.hirelens.search.matching.engine.scorer;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.MatchContext;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SalaryMatchScorerTest {

    private final SalaryMatchScorer scorer = new SalaryMatchScorer();

    @Test
    void returnsNeutralWhenExpectationMissing() {
        Candidate candidate = new Candidate();
        Job job = new Job();
        job.setSalaryMin(new BigDecimal("100000"));
        job.setSalaryMax(new BigDecimal("140000"));

        var score = scorer.score(new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isEqualTo(0.55);
    }

    @Test
    void scoresPerfectOverlapWhenExpectationWithinRange() {
        Candidate candidate = new Candidate();
        Job job = new Job();
        job.setSalaryMin(new BigDecimal("100000"));
        job.setSalaryMax(new BigDecimal("140000"));

        var score =
                scorer.score(
                        new MatchContext(
                                candidate,
                                Optional.empty(),
                                Optional.empty(),
                                job,
                                Optional.empty(),
                                Optional.of(new BigDecimal("120000"))));

        assertThat(score.rawScore()).isEqualTo(1.0);
    }

    @Test
    void penalizesExpectationAboveMaximum() {
        Candidate candidate = new Candidate();
        Job job = new Job();
        job.setSalaryMin(new BigDecimal("100000"));
        job.setSalaryMax(new BigDecimal("120000"));

        var score =
                scorer.score(
                        new MatchContext(
                                candidate,
                                Optional.empty(),
                                Optional.empty(),
                                job,
                                Optional.empty(),
                                Optional.of(new BigDecimal("150000"))));

        assertThat(score.rawScore()).isLessThan(1.0);
    }
}
