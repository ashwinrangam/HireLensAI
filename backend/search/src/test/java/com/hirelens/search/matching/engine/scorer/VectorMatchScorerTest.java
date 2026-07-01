package com.hirelens.search.matching.engine.scorer;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.MatchContext;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class VectorMatchScorerTest {

    private final VectorMatchScorer scorer = new VectorMatchScorer();

    @Test
    void returnsNeutralWhenEmbeddingsMissing() {
        Candidate candidate = new Candidate();
        Job job = new Job();

        var score = scorer.score(new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isEqualTo(0.5);
    }

    @Test
    void scoresIdenticalVectorsHighly() {
        float[] vector = {1.0f, 0.0f, 0.0f};
        Candidate candidate = new Candidate();
        Job job = new Job();

        var score =
                scorer.score(
                        new MatchContext(
                                candidate,
                                Optional.empty(),
                                Optional.of(vector),
                                job,
                                Optional.of(vector),
                                Optional.empty()));

        assertThat(score.rawScore()).isGreaterThan(0.9);
    }
}
