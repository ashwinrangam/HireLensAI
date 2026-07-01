package com.hirelens.integration.service;

import com.hirelens.integration.dto.IntegrationDto;
import com.hirelens.integration.repository.IntegrationRepository;
import org.springframework.stereotype.Service;

@Service
public class IntegrationService {

    private final IntegrationRepository repository;

    public IntegrationService(IntegrationRepository repository) {
        this.repository = repository;
    }

    public IntegrationDto getById(Long id) {
        return repository
                .findById(id)
                .map(entity -> new IntegrationDto(entity.getId()))
                .orElse(null);
    }
}
