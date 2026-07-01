package com.hirelens.employer.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.employer.dto.EmployerDto;
import com.hirelens.employer.service.EmployerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employer")
public class EmployerController {

    private final EmployerService service;

    public EmployerController(EmployerService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ApiResponse<EmployerDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(service.getById(id));
    }
}
