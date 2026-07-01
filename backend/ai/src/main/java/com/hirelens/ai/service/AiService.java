package com.hirelens.ai.service;

import com.hirelens.ai.dto.AiDto;
import com.hirelens.ai.repository.AiRepository;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    private final AiRepository repository;

    public AiService(AiRepository repository) {
        this.repository = repository;
    }

    public AiDto getById(Long id) {
        return repository.findById(id).map(entity -> new AiDto(entity.getId())).orElse(null);
    }
}
