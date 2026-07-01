package com.hirelens.ai.entity;

import com.hirelens.common.entity.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resume_enrichments")
public class ResumeEnrichment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resume_id", nullable = false, unique = true)
    private Long resumeId;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private EnrichmentStatus status = EnrichmentStatus.QUEUED;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 32)
    private EnrichmentReviewStatus reviewStatus = EnrichmentReviewStatus.PENDING_REVIEW;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private SeniorityLevel seniority;

    @Column(name = "seniority_confidence", precision = 5, scale = 4)
    private BigDecimal seniorityConfidence;

    @Column(name = "error_reason", length = 1024)
    private String errorReason;

    @OneToMany(mappedBy = "enrichment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EnrichmentSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "enrichment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EnrichmentExperience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "enrichment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EnrichmentTitle> titles = new ArrayList<>();

    @OneToMany(mappedBy = "enrichment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EnrichmentDomain> domains = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public EnrichmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrichmentStatus status) {
        this.status = status;
    }

    public EnrichmentReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(EnrichmentReviewStatus reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public SeniorityLevel getSeniority() {
        return seniority;
    }

    public void setSeniority(SeniorityLevel seniority) {
        this.seniority = seniority;
    }

    public BigDecimal getSeniorityConfidence() {
        return seniorityConfidence;
    }

    public void setSeniorityConfidence(BigDecimal seniorityConfidence) {
        this.seniorityConfidence = seniorityConfidence;
    }

    public String getErrorReason() {
        return errorReason;
    }

    public void setErrorReason(String errorReason) {
        this.errorReason = errorReason;
    }

    public List<EnrichmentSkill> getSkills() {
        return skills;
    }

    public void setSkills(List<EnrichmentSkill> skills) {
        this.skills = skills;
    }

    public List<EnrichmentExperience> getExperiences() {
        return experiences;
    }

    public void setExperiences(List<EnrichmentExperience> experiences) {
        this.experiences = experiences;
    }

    public List<EnrichmentTitle> getTitles() {
        return titles;
    }

    public void setTitles(List<EnrichmentTitle> titles) {
        this.titles = titles;
    }

    public List<EnrichmentDomain> getDomains() {
        return domains;
    }

    public void setDomains(List<EnrichmentDomain> domains) {
        this.domains = domains;
    }

    public void clearStructuredResults() {
        skills.clear();
        experiences.clear();
        titles.clear();
        domains.clear();
    }
}
