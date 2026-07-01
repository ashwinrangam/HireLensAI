package com.hirelens.integration.ats.entity;

import com.hirelens.common.entity.AuditableEntity;
import com.hirelens.integration.ats.AtsSyncJobStatus;
import com.hirelens.integration.ats.AtsSyncType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ats_sync_jobs")
public class AtsSyncJobEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "connection_id", nullable = false)
    private AtsConnectionEntity connection;

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_type", nullable = false, length = 32)
    private AtsSyncType syncType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AtsSyncJobStatus status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "records_processed", nullable = false)
    private int recordsProcessed;

    @Column(name = "error_reason", columnDefinition = "TEXT")
    private String errorReason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AtsConnectionEntity getConnection() {
        return connection;
    }

    public void setConnection(AtsConnectionEntity connection) {
        this.connection = connection;
    }

    public AtsSyncType getSyncType() {
        return syncType;
    }

    public void setSyncType(AtsSyncType syncType) {
        this.syncType = syncType;
    }

    public AtsSyncJobStatus getStatus() {
        return status;
    }

    public void setStatus(AtsSyncJobStatus status) {
        this.status = status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public int getRecordsProcessed() {
        return recordsProcessed;
    }

    public void setRecordsProcessed(int recordsProcessed) {
        this.recordsProcessed = recordsProcessed;
    }

    public String getErrorReason() {
        return errorReason;
    }

    public void setErrorReason(String errorReason) {
        this.errorReason = errorReason;
    }
}
