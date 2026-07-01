package com.hirelens.candidate.controller;

import com.hirelens.candidate.dto.ResumeDto;
import com.hirelens.candidate.service.ResumeService;
import com.hirelens.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/candidates/resumes")
@Tag(name = "Candidate Resumes", description = "Secure resume upload and metadata APIs")
@SecurityRequirement(name = "bearerAuth")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload a candidate resume (PDF, DOC, DOCX)")
    public ApiResponse<ResumeDto> uploadResume(@RequestPart("file") MultipartFile file) {
        return ApiResponse.ok("Resume uploaded successfully", resumeService.uploadResume(file));
    }

    @GetMapping
    @Operation(summary = "List resumes for the authenticated candidate")
    public ApiResponse<List<ResumeDto>> listResumes() {
        return ApiResponse.ok(resumeService.listCurrentCandidateResumes());
    }

    @GetMapping("/{resumeId}")
    @Operation(summary = "Get resume metadata by ID")
    public ApiResponse<ResumeDto> getResume(@PathVariable Long resumeId) {
        return ApiResponse.ok(resumeService.getResume(resumeId));
    }

    @DeleteMapping("/{resumeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate a resume for the authenticated candidate")
    public void deleteResume(@PathVariable Long resumeId) {
        resumeService.deactivateResume(resumeId);
    }
}
