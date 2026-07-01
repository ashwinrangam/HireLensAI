package com.hirelens.integration.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.integration.dto.IntegrationDto;
import com.hirelens.integration.service.IntegrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/integration")
public class IntegrationController {

    private final IntegrationService service;

    public IntegrationController(IntegrationService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ApiResponse<IntegrationDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(service.getById(id));
    }
}
