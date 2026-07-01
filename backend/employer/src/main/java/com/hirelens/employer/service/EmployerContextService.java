package com.hirelens.employer.service;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.exception.UnauthorizedException;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.repository.EmployerRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerContextService {

    private final EmployerRepository employerRepository;

    public EmployerContextService(EmployerRepository employerRepository) {
        this.employerRepository = employerRepository;
    }

    public AuthenticatedUser requireAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new UnauthorizedException("Authentication required");
        }
        return user;
    }

    public AuthenticatedUser requireEmployerRole() {
        AuthenticatedUser user = requireAuthenticatedUser();
        if (user.getRole() != Role.EMPLOYER_ADMIN
                && user.getRole() != Role.RECRUITER
                && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Employer access required");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public Employer requireActiveEmployerProfile() {
        AuthenticatedUser user = requireEmployerRole();
        return employerRepository
                .findByUser_IdAndActiveTrue(user.getId())
                .orElseThrow(() -> new NotFoundException("Employer profile not found"));
    }
}
