package com.hirelens.search.matching.explanation;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.entity.SkillType;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.explanation.dto.MissingSkillItem;
import com.hirelens.search.matching.explanation.dto.MissingSkills;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MissingSkillsDetectorTest {

    private final MissingSkillsDetector detector = new MissingSkillsDetector();

    @Test
    void classifiesMissingJobSkillsAsRequired() {
        Candidate candidate = candidateWithSkills(List.of("java", "spring"));
        Job job = jobWithSkills(List.of("java", "kubernetes", "postgresql"));
        MatchContext context = new MatchContext(candidate, Optional.empty(), Optional.empty(), job, Optional.empty(), Optional.empty());

        MissingSkills missing = detector.detect(context);

        assertThat(missing.required()).extracting(MissingSkillItem::skill).contains("Kubernetes", "Postgresql");
        assertThat(missing.preferred()).isEmpty();
    }

    @Test
    void classifiesPartialEnrichmentMatchesAsPreferred() {
        Candidate candidate = candidateWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java", "kubernetes"));
        ResumeEnrichment enrichment = enrichmentWithSkill("kubernetes platform");
        MatchContext context =
                new MatchContext(
                        candidate, Optional.of(enrichment), Optional.empty(), job, Optional.empty(), Optional.empty());

        MissingSkills missing = detector.detect(context);

        assertThat(missing.preferred()).extracting(MissingSkillItem::skill).contains("Kubernetes");
        assertThat(missing.preferred().get(0).recommendation()).contains("enrichment");
    }

    private Candidate candidateWithSkills(List<String> skills) {
        Candidate candidate = new Candidate();
        candidate.setId(1L);
        candidate.setSkills(new ArrayList<>(skills));
        return candidate;
    }

    private Job jobWithSkills(List<String> skills) {
        Job job = new Job();
        job.setId(10L);
        job.setTitle("Platform Engineer");
        job.setSkills(new ArrayList<>(skills));
        return job;
    }

    private ResumeEnrichment enrichmentWithSkill(String skillName) {
        ResumeEnrichment enrichment = new ResumeEnrichment();
        EnrichmentSkill skill = new EnrichmentSkill();
        skill.setName(skillName);
        skill.setNormalizedName(skillName);
        skill.setSkillType(SkillType.TECHNICAL);
        skill.setEnrichment(enrichment);
        enrichment.getSkills().add(skill);
        return enrichment;
    }
}
