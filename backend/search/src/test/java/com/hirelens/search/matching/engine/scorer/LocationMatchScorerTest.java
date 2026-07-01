package com.hirelens.search.matching.engine.scorer;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.search.matching.engine.MatchContext;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LocationMatchScorerTest {

    private final LocationMatchScorer scorer = new LocationMatchScorer();

    @Test
    void scoresRemoteJobHighlyForRemoteCandidate() {
        Candidate candidate = new Candidate();
        candidate.setLocation("Remote");
        Job job = new Job();
        job.setRemoteStatus(RemoteStatus.REMOTE);
        job.setLocation("Anywhere");

        var score = scorer.score(new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isGreaterThanOrEqualTo(0.85);
    }

    @Test
    void penalizesLocationMismatchForOnsiteRole() {
        Candidate candidate = new Candidate();
        candidate.setLocation("Austin, TX");
        Job job = new Job();
        job.setRemoteStatus(RemoteStatus.ONSITE);
        job.setLocation("New York, NY");

        var score = scorer.score(new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isLessThan(0.5);
    }
}
