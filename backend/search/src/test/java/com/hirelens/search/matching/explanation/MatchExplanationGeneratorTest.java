package com.hirelens.search.matching.explanation;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.dto.MatchExplanations;
import com.hirelens.search.matching.engine.dto.MatchScoreBreakdown;
import com.hirelens.search.matching.engine.dto.MatchScoreResponse;
import com.hirelens.search.matching.explanation.dto.MissingSkills;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MatchExplanationGeneratorTest {

    private final MatchExplanationGenerator generator = new MatchExplanationGenerator();

    @Test
    void buildsCandidateFacingNarrativeWithDisclaimer() {
        Candidate candidate = new Candidate();
        candidate.setId(1L);
        candidate.setSkills(List.of("java", "spring"));

        Job job = new Job();
        job.setId(2L);
        job.setTitle("Backend Engineer");
        job.setSkills(List.of("java", "spring", "kafka"));

        MatchContext context =
                new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty());

        MatchScoreResponse score =
                new MatchScoreResponse(
                        1L,
                        2L,
                        78,
                        new MatchScoreBreakdown(80, 75, 60, 70, 55, null),
                        new MatchExplanations(List.of("Skills: overlap"), List.of()));

        List<FactorScore> factorScores =
                List.of(
                        new FactorScore("skills", 0.8, "Matched skills: java, spring"),
                        new FactorScore("experience", 0.75, "Seniority aligns"),
                        new FactorScore("domain", 0.6, "Shared domains: cloud"),
                        new FactorScore("location", 0.7, "Role is fully remote"),
                        new FactorScore("salary", 0.55, "Salary expectation not provided"));

        MissingSkills missingSkills = new MissingSkills(List.of(), List.of(), List.of());

        var response =
                generator.generate(
                        score,
                        context,
                        factorScores,
                        missingSkills,
                        MatchExplanationAudience.CANDIDATE,
                        false);

        assertThat(response.audience()).isEqualTo(MatchExplanationAudience.CANDIDATE);
        assertThat(response.disclaimer()).isEqualTo(MatchExplanationGenerator.DISCLAIMER);
        assertThat(response.narrativeSummary()).contains("Backend Engineer");
        assertThat(response.positiveContributors()).isNotEmpty();
        assertThat(response.scoreBreakdown().skills()).isEqualTo(80);
        assertThat(response.stale()).isFalse();
    }

    @Test
    void buildsRecruiterFacingNarrativeWithNegativeContributors() {
        Candidate candidate = new Candidate();
        candidate.setId(1L);
        candidate.setSkills(List.of("java"));

        Job job = new Job();
        job.setId(2L);
        job.setTitle("Staff Engineer");
        job.setSkills(List.of("java", "rust"));

        MatchContext context =
                new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty());

        MatchScoreResponse score =
                new MatchScoreResponse(
                        1L,
                        2L,
                        52,
                        new MatchScoreBreakdown(50, 40, 35, 45, 50, null),
                        new MatchExplanations(List.of(), List.of("Experience: gap")));

        List<FactorScore> factorScores =
                List.of(
                        new FactorScore("skills", 0.5, "Limited overlap"),
                        new FactorScore("experience", 0.4, "Role expects senior"),
                        new FactorScore("domain", 0.35, "Limited domain overlap data"),
                        new FactorScore("location", 0.45, "Partial location alignment"),
                        new FactorScore("salary", 0.5, "No salary range listed"));

        MissingSkills missingSkills =
                new MissingSkills(
                        List.of(new com.hirelens.search.matching.explanation.dto.MissingSkillItem("Rust", "Add Rust")),
                        List.of(),
                        List.of());

        var response =
                generator.generate(
                        score,
                        context,
                        factorScores,
                        missingSkills,
                        MatchExplanationAudience.RECRUITER,
                        true);

        assertThat(response.audience()).isEqualTo(MatchExplanationAudience.RECRUITER);
        assertThat(response.narrativeSummary()).contains("applicant");
        assertThat(response.negativeContributors()).isNotEmpty();
        assertThat(response.stale()).isTrue();
    }
}
