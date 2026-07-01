package com.hirelens.employer.service;

import com.hirelens.employer.dto.EmployerDto;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.repository.EmployerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerService {

    private final EmployerRepository repository;

    public EmployerService(EmployerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public EmployerDto getById(Long id) {
        return repository.findById(id).map(this::toDto).orElse(null);
    }

    private EmployerDto toDto(Employer employer) {
        return new EmployerDto(
                employer.getId(),
                employer.getUser().getId(),
                employer.getCompany().getId(),
                employer.getJobTitle(),
                employer.getDepartment(),
                employer.getAccountStatus());
    }
}
