package com.hirelens.candidate.controller;

import com.hirelens.candidate.dto.CandidateDto;
import com.hirelens.candidate.service.CandidateService;
import com.hirelens.common.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/candidate")
public class CandidateController {

    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ApiResponse<CandidateDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(service.getById(id));
    }
}
