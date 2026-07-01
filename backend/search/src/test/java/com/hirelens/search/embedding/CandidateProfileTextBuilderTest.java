package com.hirelens.search.embedding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.hirelens.ai.entity.EnrichmentDomain;
import com.hirelens.ai.entity.EnrichmentExperience;
import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.EnrichmentTitle;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.entity.SeniorityLevel;
import com.hirelens.ai.repository.ResumeEnrichmentRepository;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.candidate.repository.ResumeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CandidateProfileTextBuilderTest {

    @Mock private CandidateRepository candidateRepository;
    @Mock private ResumeRepository resumeRepository;
    @Mock private ResumeEnrichmentRepository enrichmentRepository;

    private CandidateProfileTextBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new CandidateProfileTextBuilder(
                candidateRepository, resumeRepository, enrichmentRepository);
    }

    @Test
    void buildsProfileTextFromResumeEnrichmentAndCandidateFields() {
        Candidate candidate = new Candidate();
        candidate.setId(10L);
        candidate.setFirstName("Alex");
        candidate.setLastName("Rivera");
        candidate.setHeadline("Senior Backend Engineer");
        candidate.setSkills(List.of("Java"));
        candidate.setExperienceSummary("Built payment platforms.");

        Resume resume = new Resume();
        resume.setId(20L);
        resume.setCandidate(candidate);
        resume.setParsedStatus(ResumeParsedStatus.PARSED);
        resume.setExtractedText("Experienced Java engineer with Spring Boot expertise.");

        ResumeEnrichment enrichment = new ResumeEnrichment();
        enrichment.setId(30L);
        enrichment.setStatus(EnrichmentStatus.COMPLETED);
        enrichment.setSeniority(SeniorityLevel.SENIOR);

        EnrichmentSkill skill = new EnrichmentSkill();
        skill.setName("Spring Boot");
        skill.setNormalizedName("Spring Boot");
        enrichment.getSkills().add(skill);

        EnrichmentExperience experience = new EnrichmentExperience();
        experience.setTitle("Software Engineer");
        experience.setCompany("Acme Corp");
        experience.setStartDate("2020-01");
        experience.setEndDate("2024-01");
        experience.setSummary("Led API modernization.");
        enrichment.getExperiences().add(experience);

        EnrichmentTitle title = new EnrichmentTitle();
        title.setTitle("Backend Engineer");
        title.setRoleCategory("engineering");
        enrichment.getTitles().add(title);

        EnrichmentDomain domain = new EnrichmentDomain();
        domain.setDomain("fintech");
        enrichment.getDomains().add(domain);

        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));
        when(resumeRepository.findById(20L)).thenReturn(Optional.of(resume));
        when(enrichmentRepository.findByResumeId(20L)).thenReturn(Optional.of(enrichment));

        var profileText = builder.build(10L, 20L);

        assertThat(profileText.candidateId()).isEqualTo(10L);
        assertThat(profileText.resumeId()).isEqualTo(20L);
        assertThat(profileText.enrichmentId()).isEqualTo(30L);
        assertThat(profileText.fullText())
                .contains("Senior Backend Engineer")
                .contains("Experienced Java engineer")
                .contains("Spring Boot")
                .contains("Software Engineer")
                .contains("Backend Engineer")
                .contains("fintech")
                .contains("senior");
        assertThat(profileText.skills()).contains("Java", "Spring Boot");
        assertThat(profileText.domains()).containsExactly("fintech");
        assertThat(profileText.seniority()).isEqualTo("senior");
        assertThat(profileText.sourceHash()).isNotBlank();
        assertThat(profileText.summary()).contains("Senior Backend Engineer");
    }
}
