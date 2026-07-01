package com.hirelens.jobs.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.jobs.dto.JobDto;
import com.hirelens.jobs.service.JobsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobsController {

    private final JobsService service;

    public JobsController(JobsService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ApiResponse<JobDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(service.getById(id));
    }
}
