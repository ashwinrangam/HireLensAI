package com.hirelens.search.entity;

import com.hirelens.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "candidate_embeddings")
public class CandidateEmbedding extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidate_id", nullable = false, unique = true)
    private Long candidateId;

    @Column(name = "resume_id", nullable = false)
    private Long resumeId;

    @Column(name = "enrichment_id")
    private Long enrichmentId;

    @Column(name = "model_name", nullable = false, length = 128)
    private String modelName;

    @Column(name = "vector_version", nullable = false, length = 32)
    private String vectorVersion;

    @Column(name = "source_hash", nullable = false, length = 64)
    private String sourceHash;

    @Column(nullable = false)
    private int dimensions;

    @Column(name = "embedding_vector", nullable = false, columnDefinition = "TEXT")
    private String embeddingVector;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "index_status", nullable = false, length = 32)
    private EmbeddingIndexStatus indexStatus = EmbeddingIndexStatus.PENDING;

    @Column(name = "index_error_reason", length = 1024)
    private String indexErrorReason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Long getEnrichmentId() {
        return enrichmentId;
    }

    public void setEnrichmentId(Long enrichmentId) {
        this.enrichmentId = enrichmentId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getVectorVersion() {
        return vectorVersion;
    }

    public void setVectorVersion(String vectorVersion) {
        this.vectorVersion = vectorVersion;
    }

    public String getSourceHash() {
        return sourceHash;
    }

    public void setSourceHash(String sourceHash) {
        this.sourceHash = sourceHash;
    }

    public int getDimensions() {
        return dimensions;
    }

    public void setDimensions(int dimensions) {
        this.dimensions = dimensions;
    }

    public String getEmbeddingVector() {
        return embeddingVector;
    }

    public void setEmbeddingVector(String embeddingVector) {
        this.embeddingVector = embeddingVector;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

    public EmbeddingIndexStatus getIndexStatus() {
        return indexStatus;
    }

    public void setIndexStatus(EmbeddingIndexStatus indexStatus) {
        this.indexStatus = indexStatus;
    }

    public String getIndexErrorReason() {
        return indexErrorReason;
    }

    public void setIndexErrorReason(String indexErrorReason) {
        this.indexErrorReason = indexErrorReason;
    }
}
