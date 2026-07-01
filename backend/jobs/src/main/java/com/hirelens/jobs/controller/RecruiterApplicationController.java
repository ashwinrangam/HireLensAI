package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.dto.AddTagRequest;
import com.hirelens.jobs.dto.ApplicationStageResponse;
import com.hirelens.jobs.dto.CreateNoteRequest;
import com.hirelens.jobs.dto.NoteResponse;
import com.hirelens.jobs.dto.TagResponse;
import com.hirelens.jobs.dto.UpdateStageRequest;
import com.hirelens.jobs.service.RecruiterApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer/applications")
@Tag(name = "Recruiter Applications", description = "Recruiter actions on job applications")
@SecurityRequirement(name = "bearerAuth")
public class RecruiterApplicationController {

    private final RecruiterApplicationService recruiterApplicationService;

    public RecruiterApplicationController(RecruiterApplicationService recruiterApplicationService) {
        this.recruiterApplicationService = recruiterApplicationService;
    }

    @PatchMapping("/{applicationId}/stage")
    @Operation(summary = "Move a candidate to a new pipeline stage")
    public ApiResponse<ApplicationStageResponse> updateStage(
            @PathVariable Long applicationId, @Valid @RequestBody UpdateStageRequest request) {
        return ApiResponse.ok(
                "Stage updated",
                recruiterApplicationService.updateStage(applicationId, request));
    }

    @PostMapping("/{applicationId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a recruiter note to an application")
    public ApiResponse<NoteResponse> addNote(
            @PathVariable Long applicationId, @Valid @RequestBody CreateNoteRequest request) {
        return ApiResponse.ok(
                "Note added", recruiterApplicationService.addNote(applicationId, request));
    }

    @GetMapping("/{applicationId}/notes")
    @Operation(summary = "List recruiter notes for an application")
    public ApiResponse<List<NoteResponse>> listNotes(@PathVariable Long applicationId) {
        return ApiResponse.ok(recruiterApplicationService.listNotes(applicationId));
    }

    @PostMapping("/{applicationId}/tags")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a tag to an application")
    public ApiResponse<TagResponse> addTag(
            @PathVariable Long applicationId, @Valid @RequestBody AddTagRequest request) {
        return ApiResponse.ok(
                "Tag added", recruiterApplicationService.addTag(applicationId, request));
    }

    @DeleteMapping("/{applicationId}/tags/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a tag from an application")
    public void removeTag(@PathVariable Long applicationId, @PathVariable Long tagId) {
        recruiterApplicationService.removeTag(applicationId, tagId);
    }
}
