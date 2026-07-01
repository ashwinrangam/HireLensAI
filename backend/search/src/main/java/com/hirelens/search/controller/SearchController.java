package com.hirelens.search.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.search.dto.SearchDto;
import com.hirelens.search.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final SearchService service;

    public SearchController(SearchService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ApiResponse<SearchDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(service.getById(id));
    }
}
