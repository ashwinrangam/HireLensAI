package com.hirelens.candidate.service;

import com.hirelens.candidate.dto.CandidateDto;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateService {

    private final CandidateRepository repository;

    public CandidateService(CandidateRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CandidateDto getById(Long id) {
        return repository.findById(id).map(this::toDto).orElse(null);
    }

    private CandidateDto toDto(Candidate candidate) {
        return new CandidateDto(
                candidate.getId(),
                candidate.getUser().getId(),
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getHeadline(),
                candidate.getLocation(),
                candidate.getSkills(),
                candidate.getExperienceSummary(),
                candidate.getProfileStatus());
    }
}
