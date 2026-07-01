package com.hirelens.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "enrichment_experiences")
public class EnrichmentExperience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrichment_id", nullable = false)
    private ResumeEnrichment enrichment;

    @Column(length = 255)
    private String company;

    @Column(length = 255)
    private String title;

    @Column(name = "start_date", length = 64)
    private String startDate;

    @Column(name = "end_date", length = 64)
    private String endDate;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "unclear_fields", length = 512)
    private String unclearFields;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ResumeEnrichment getEnrichment() {
        return enrichment;
    }

    public void setEnrichment(ResumeEnrichment enrichment) {
        this.enrichment = enrichment;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getUnclearFields() {
        return unclearFields;
    }

    public void setUnclearFields(String unclearFields) {
        this.unclearFields = unclearFields;
    }
}
