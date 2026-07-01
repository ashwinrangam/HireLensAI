package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.ApplicationNote;
import java.time.Instant;

public record NoteResponse(
        Long id, Long applicationId, Long authorUserId, String content, Instant createdAt) {

    public static NoteResponse from(ApplicationNote note) {
        return new NoteResponse(
                note.getId(),
                note.getApplication().getId(),
                note.getAuthorUserId(),
                note.getContent(),
                note.getCreatedAt());
    }
}
