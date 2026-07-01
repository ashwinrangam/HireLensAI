package com.hirelens.search.matching.engine.scorer;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.ai.entity.EnrichmentDomain;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.MatchContext;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DomainMatchScorerTest {

    private final DomainMatchScorer scorer = new DomainMatchScorer();

    @Test
    void scoresSharedDomainsHighly() {
        Candidate candidate = new Candidate();
        candidate.setExperienceSummary("Built payment systems in fintech");
        ResumeEnrichment enrichment = new ResumeEnrichment();
        EnrichmentDomain domain = new EnrichmentDomain();
        domain.setDomain("fintech");
        enrichment.getDomains().add(domain);
        Job job = new Job();
        job.setDescription("Join our fintech platform team");

        var score = scorer.score(new MatchContext(candidate, Optional.of(enrichment), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isGreaterThan(0.0);
    }

    @Test
    void returnsLowScoreWhenNoDomainSignals() {
        Candidate candidate = new Candidate();
        Job job = new Job();
        job.setTitle("Specialist");

        var score = scorer.score(new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isEqualTo(0.3);
    }
}
