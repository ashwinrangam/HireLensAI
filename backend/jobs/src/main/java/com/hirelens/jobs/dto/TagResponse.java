package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.ApplicationTag;
import com.hirelens.jobs.entity.ApplicationTagAssignment;
import java.time.Instant;

public record TagResponse(
        Long id, Long applicationId, ApplicationTag tag, Instant createdAt, Long createdBy) {

    public static TagResponse from(ApplicationTagAssignment assignment) {
        return new TagResponse(
                assignment.getId(),
                assignment.getApplication().getId(),
                assignment.getTag(),
                assignment.getCreatedAt(),
                assignment.getCreatedBy());
    }
}
