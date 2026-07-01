package com.hirelens.integration.ats.dto;

import com.hirelens.integration.ats.AtsConnectionStatus;
import com.hirelens.integration.ats.AtsProvider;
import com.hirelens.integration.ats.entity.AtsConnectionEntity;
import java.time.Instant;

public record AtsConnectionResponse(
        Long id,
        AtsProvider provider,
        String displayName,
        AtsConnectionStatus status,
        Instant lastSyncAt,
        String errorReason,
        Instant createdAt) {

    public static AtsConnectionResponse from(AtsConnectionEntity entity) {
        return new AtsConnectionResponse(
                entity.getId(),
                entity.getProvider(),
                entity.getDisplayName(),
                entity.getStatus(),
                entity.getLastSyncAt(),
                entity.getErrorReason(),
                entity.getCreatedAt());
    }
}
