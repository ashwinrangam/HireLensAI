package com.hirelens.ai.controller;

import com.hirelens.ai.dto.AiDto;
import com.hirelens.ai.service.AiService;
import com.hirelens.common.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final AiService service;

    public AiController(AiService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ApiResponse<AiDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(service.getById(id));
    }
}
