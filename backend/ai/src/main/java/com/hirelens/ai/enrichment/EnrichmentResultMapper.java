package com.hirelens.ai.enrichment;

import com.hirelens.ai.dto.EnrichmentExtractionResponse;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedDomainDto;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedExperienceDto;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedSkillDto;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedTitleDto;
import com.hirelens.ai.entity.EnrichmentDomain;
import com.hirelens.ai.entity.EnrichmentExperience;
import com.hirelens.ai.entity.EnrichmentReviewStatus;
import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.EnrichmentTitle;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.entity.SeniorityLevel;
import com.hirelens.ai.entity.SkillType;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class EnrichmentResultMapper {

    public void applyExtraction(
            ResumeEnrichment enrichment, EnrichmentExtractionResponse response) {
        enrichment.clearStructuredResults();
        enrichment.setStatus(EnrichmentStatus.COMPLETED);
        enrichment.setReviewStatus(EnrichmentReviewStatus.PENDING_REVIEW);
        enrichment.setErrorReason(null);

        response.skills().stream()
                .map(this::toSkillEntity)
                .forEach(
                        skill -> {
                            skill.setEnrichment(enrichment);
                            enrichment.getSkills().add(skill);
                        });

        response.experiences().stream()
                .map(this::toExperienceEntity)
                .forEach(
                        experience -> {
                            experience.setEnrichment(enrichment);
                            enrichment.getExperiences().add(experience);
                        });

        response.titles().stream()
                .map(this::toTitleEntity)
                .forEach(
                        title -> {
                            title.setEnrichment(enrichment);
                            enrichment.getTitles().add(title);
                        });

        response.domains().stream()
                .map(this::toDomainEntity)
                .forEach(
                        domain -> {
                            domain.setEnrichment(enrichment);
                            enrichment.getDomains().add(domain);
                        });

        if (response.seniority() != null) {
            enrichment.setSeniority(parseSeniority(response.seniority().level()));
            enrichment.setSeniorityConfidence(response.seniority().confidence());
        }
    }

    private EnrichmentSkill toSkillEntity(ExtractedSkillDto dto) {
        EnrichmentSkill skill = new EnrichmentSkill();
        skill.setName(dto.name().trim());
        skill.setNormalizedName(normalizeSkillName(dto.name()));
        skill.setSkillType(parseSkillType(dto.type()));
        skill.setConfidence(dto.confidence());
        return skill;
    }

    private EnrichmentExperience toExperienceEntity(ExtractedExperienceDto dto) {
        EnrichmentExperience experience = new EnrichmentExperience();
        experience.setCompany(dto.company());
        experience.setTitle(dto.title());
        experience.setStartDate(dto.startDate());
        experience.setEndDate(dto.endDate());
        experience.setSummary(dto.summary());
        if (dto.unclearFields() != null && !dto.unclearFields().isEmpty()) {
            experience.setUnclearFields(String.join(",", dto.unclearFields()));
        }
        return experience;
    }

    private EnrichmentTitle toTitleEntity(ExtractedTitleDto dto) {
        EnrichmentTitle title = new EnrichmentTitle();
        title.setTitle(dto.title().trim());
        title.setRoleCategory(dto.roleCategory());
        title.setCurrent(dto.current());
        return title;
    }

    private EnrichmentDomain toDomainEntity(ExtractedDomainDto dto) {
        EnrichmentDomain domain = new EnrichmentDomain();
        domain.setDomain(dto.domain().trim().toLowerCase(Locale.ROOT));
        domain.setConfidence(dto.confidence());
        return domain;
    }

    private SkillType parseSkillType(String type) {
        if (type == null) {
            return SkillType.TECHNICAL;
        }
        return "SOFT".equalsIgnoreCase(type) ? SkillType.SOFT : SkillType.TECHNICAL;
    }

    private SeniorityLevel parseSeniority(String level) {
        try {
            return SeniorityLevel.valueOf(level.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return SeniorityLevel.MID;
        }
    }

    private String normalizeSkillName(String name) {
        return java.util.Arrays.stream(name.trim().split("\\s+"))
                .filter(part -> !part.isBlank())
                .map(
                        part ->
                                part.length() == 1
                                        ? part.toUpperCase(Locale.ROOT)
                                        : part.substring(0, 1).toUpperCase(Locale.ROOT)
                                                + part.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));
    }
}
