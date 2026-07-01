package com.hirelens.search.matching.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.search.matching.engine.scorer.DomainMatchScorer;
import com.hirelens.search.matching.engine.scorer.ExperienceMatchScorer;
import com.hirelens.search.matching.engine.scorer.LocationMatchScorer;
import com.hirelens.search.matching.engine.scorer.SalaryMatchScorer;
import com.hirelens.search.matching.engine.scorer.SkillsMatchScorer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MatchExplanationBuilderTest {

    private final MatchExplanationBuilder builder = new MatchExplanationBuilder();

    @Test
    void buildsPositiveAndNegativeExplanations() {
        Candidate candidate = new Candidate();
        candidate.setSkills(List.of("Java", "Spring"));
        Job job = new Job();
        job.setSkills(List.of("Java", "Kubernetes"));
        job.setRemoteStatus(RemoteStatus.REMOTE);
        job.setLocation("Remote");

        MatchContext context =
                new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty());

        Map<String, FactorScore> factorScores = new HashMap<>();
        factorScores.put("skills", new SkillsMatchScorer().score(context));
        factorScores.put("experience", new ExperienceMatchScorer().score(context));
        factorScores.put("domain", new DomainMatchScorer().score(context));
        factorScores.put("location", new LocationMatchScorer().score(context));
        factorScores.put("salary", new SalaryMatchScorer().score(context));

        var explanations = builder.buildExplanations(context, factorScores);

        assertThat(explanations.positives()).isNotEmpty();
        assertThat(explanations.negatives()).isNotEmpty();
    }
}
