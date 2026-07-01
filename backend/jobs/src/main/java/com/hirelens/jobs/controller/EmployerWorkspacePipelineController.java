package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.dto.PipelineResponse;
import com.hirelens.jobs.dto.StageChangeResponse;
import com.hirelens.jobs.dto.UpdateStageRequest;
import com.hirelens.jobs.service.EmployerPipelineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employer/pipeline")
@Tag(name = "Employer Workspace Pipeline", description = "Employer hiring pipeline APIs")
@SecurityRequirement(name = "bearerAuth")
public class EmployerWorkspacePipelineController {

    private final EmployerPipelineService pipelineService;

    public EmployerWorkspacePipelineController(EmployerPipelineService pipelineService) {
        this.pipelineService = pipelineService;
    }

    @GetMapping
    @Operation(summary = "Get hiring pipeline grouped by stage")
    public ApiResponse<PipelineResponse> getPipeline(
            @Parameter(description = "Optional filter by job ID") @RequestParam(required = false)
                    Long jobId) {
        return ApiResponse.ok(pipelineService.getPipeline(jobId));
    }

    @PatchMapping("/{applicationId}/stage")
    @Operation(summary = "Move a candidate to a new pipeline stage")
    public ApiResponse<StageChangeResponse> updateStage(
            @PathVariable Long applicationId, @Valid @RequestBody UpdateStageRequest request) {
        return ApiResponse.ok(
                "Pipeline stage updated", pipelineService.updateStage(applicationId, request));
    }
}
