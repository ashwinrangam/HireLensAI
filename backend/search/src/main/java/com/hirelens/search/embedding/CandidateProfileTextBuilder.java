package com.hirelens.search.embedding;

import com.hirelens.ai.entity.EnrichmentDomain;
import com.hirelens.ai.entity.EnrichmentExperience;
import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.EnrichmentTitle;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.repository.ResumeEnrichmentRepository;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.search.embedding.model.CandidateProfileText;
import com.hirelens.search.exception.EmbeddingProcessingException;
import com.hirelens.search.util.SourceHashUtil;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateProfileTextBuilder {

    private final CandidateRepository candidateRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeEnrichmentRepository enrichmentRepository;

    public CandidateProfileTextBuilder(
            CandidateRepository candidateRepository,
            ResumeRepository resumeRepository,
            ResumeEnrichmentRepository enrichmentRepository) {
        this.candidateRepository = candidateRepository;
        this.resumeRepository = resumeRepository;
        this.enrichmentRepository = enrichmentRepository;
    }

    @Transactional(readOnly = true)
    public CandidateProfileText build(Long candidateId, Long resumeId) {
        Candidate candidate =
                candidateRepository
                        .findById(candidateId)
                        .orElseThrow(
                                () -> new NotFoundException("Candidate not found: " + candidateId));

        Resume resume =
                resumeRepository
                        .findById(resumeId)
                        .orElseThrow(() -> new NotFoundException("Resume not found: " + resumeId));

        if (!resume.getCandidate().getId().equals(candidateId)) {
            throw new EmbeddingProcessingException("Resume does not belong to candidate");
        }
        if (resume.getParsedStatus() != ResumeParsedStatus.PARSED) {
            throw new EmbeddingProcessingException("Resume must be parsed before embedding");
        }

        ResumeEnrichment enrichment =
                enrichmentRepository
                        .findByResumeId(resumeId)
                        .filter(item -> item.getStatus() == EnrichmentStatus.COMPLETED)
                        .orElseThrow(
                                () ->
                                        new EmbeddingProcessingException(
                                                "Completed enrichment not found for resume"));

        List<String> skills = mergeSkills(candidate, enrichment);
        List<String> domains = enrichment.getDomains().stream()
                .map(EnrichmentDomain::getDomain)
                .distinct()
                .toList();
        String seniority =
                enrichment.getSeniority() != null
                        ? enrichment.getSeniority().name().toLowerCase(Locale.ROOT)
                        : null;

        StringBuilder builder = new StringBuilder();
        appendSection(builder, "Name", candidate.getFirstName() + " " + candidate.getLastName());
        appendSection(builder, "Headline", candidate.getHeadline());
        appendSection(builder, "Resume Text", resume.getExtractedText());
        appendSection(builder, "Skills", String.join(", ", skills));
        appendSection(builder, "Experience", formatExperiences(enrichment.getExperiences()));
        appendSection(builder, "Titles", formatTitles(enrichment.getTitles()));
        appendSection(builder, "Domains", String.join(", ", domains));
        appendSection(builder, "Seniority", seniority);
        appendSection(builder, "Experience Summary", candidate.getExperienceSummary());

        String fullText = builder.toString().trim();
        String summary = buildSummary(candidate, skills, seniority, domains);

        return new CandidateProfileText(
                candidateId,
                resumeId,
                enrichment.getId(),
                fullText,
                SourceHashUtil.sha256(fullText),
                candidate.getHeadline(),
                skills,
                domains,
                seniority,
                summary);
    }

    private List<String> mergeSkills(Candidate candidate, ResumeEnrichment enrichment) {
        Set<String> merged = new LinkedHashSet<>();
        candidate.getSkills().stream().map(this::normalizeToken).forEach(merged::add);
        enrichment.getSkills().stream()
                .map(EnrichmentSkill::getNormalizedName)
                .map(this::normalizeToken)
                .forEach(merged::add);
        return new ArrayList<>(merged);
    }

    private String formatExperiences(List<EnrichmentExperience> experiences) {
        return experiences.stream()
                .map(
                        experience ->
                                String.join(
                                        " | ",
                                        nonBlank(experience.getTitle()),
                                        nonBlank(experience.getCompany()),
                                        nonBlank(experience.getStartDate()),
                                        nonBlank(experience.getEndDate()),
                                        nonBlank(experience.getSummary())))
                .collect(Collectors.joining("\n"));
    }

    private String formatTitles(List<EnrichmentTitle> titles) {
        return titles.stream()
                .map(
                        title ->
                                title.getTitle()
                                        + (title.getRoleCategory() != null
                                                ? " (" + title.getRoleCategory() + ")"
                                                : ""))
                .collect(Collectors.joining(", "));
    }

    private String buildSummary(
            Candidate candidate, List<String> skills, String seniority, List<String> domains) {
        return String.join(
                " ",
                nonBlank(candidate.getHeadline()),
                seniority != null ? seniority + " level" : "",
                skills.isEmpty() ? "" : "skills: " + String.join(", ", skills),
                domains.isEmpty() ? "" : "domains: " + String.join(", ", domains));
    }

    private void appendSection(StringBuilder builder, String label, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        builder.append(label).append(":\n").append(value.trim()).append("\n\n");
    }

    private String normalizeToken(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim();
    }

    private String nonBlank(String value) {
        return value == null ? "" : value.trim();
    }
}
