package com.hirelens.search.matching.engine.scorer;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.entity.SkillType;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.MatchContext;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SkillsMatchScorerTest {

    private final SkillsMatchScorer scorer = new SkillsMatchScorer();

    @Test
    void scoresPerfectOverlapAsOne() {
        Candidate candidate = candidateWithSkills("Java", "Spring");
        Job job = jobWithSkills("Java", "Spring");

        var score = scorer.score(new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isEqualTo(1.0);
        assertThat(score.detail()).contains("java");
    }

    @Test
    void scoresPartialOverlapBetweenZeroAndOne() {
        Candidate candidate = candidateWithSkills("Java", "Python");
        Job job = jobWithSkills("Java", "Kubernetes");

        var score = scorer.score(new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isBetween(0.0, 1.0);
        assertThat(score.rawScore()).isGreaterThan(0.0);
    }

    @Test
    void includesEnrichmentSkills() {
        Candidate candidate = candidateWithSkills("Python");
        ResumeEnrichment enrichment = new ResumeEnrichment();
        enrichment.setStatus(EnrichmentStatus.COMPLETED);
        EnrichmentSkill skill = new EnrichmentSkill();
        skill.setName("Java");
        skill.setNormalizedName("java");
        skill.setSkillType(SkillType.TECHNICAL);
        enrichment.getSkills().add(skill);
        Job job = jobWithSkills("Java");

        var score = scorer.score(new MatchContext(candidate, Optional.of(enrichment), Optional.empty(), job, Optional.empty(), Optional.empty()));

        assertThat(score.rawScore()).isGreaterThan(0.0);
    }

    private Candidate candidateWithSkills(String... skills) {
        Candidate candidate = new Candidate();
        candidate.setId(1L);
        candidate.setSkills(List.of(skills));
        return candidate;
    }

    private Job jobWithSkills(String... skills) {
        Job job = new Job();
        job.setId(10L);
        job.setTitle("Engineer");
        job.setSkills(List.of(skills));
        return job;
    }
}
