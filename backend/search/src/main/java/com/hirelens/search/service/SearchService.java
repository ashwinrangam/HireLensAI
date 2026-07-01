package com.hirelens.search.service;

import com.hirelens.search.dto.SearchDto;
import com.hirelens.search.repository.SearchRepository;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final SearchRepository repository;

    public SearchService(SearchRepository repository) {
        this.repository = repository;
    }

    public SearchDto getById(Long id) {
        return repository.findById(id).map(entity -> new SearchDto(entity.getId())).orElse(null);
    }
}
