package com.hirelens.common.dto;

import java.time.Instant;

public record AuditMetadataDto(
        Instant createdAt, Instant updatedAt, Long createdBy, Long updatedBy) {}
