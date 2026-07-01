package com.hirelens.candidate.service;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateContextService {

    private final CandidateRepository candidateRepository;
    private final UserRepository userRepository;

    public CandidateContextService(
            CandidateRepository candidateRepository, UserRepository userRepository) {
        this.candidateRepository = candidateRepository;
        this.userRepository = userRepository;
    }

    public AuthenticatedUser requireAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new UnauthorizedException("Authentication required");
        }
        return user;
    }

    public AuthenticatedUser requireCandidateRole() {
        AuthenticatedUser user = requireAuthenticatedUser();
        if (user.getRole() != Role.CANDIDATE && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Candidate access required");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public Candidate requireActiveCandidateProfile() {
        AuthenticatedUser user = requireCandidateRole();
        return candidateRepository
                .findByUser_IdAndActiveTrue(user.getId())
                .orElseThrow(() -> new NotFoundException("Candidate profile not found"));
    }

    @Transactional
    public Candidate requireCurrentCandidate() {
        return requireActiveCandidateProfile();
    }

    public void verifyResumeOwnership(Candidate candidate, AuthenticatedUser user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (!candidate.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You do not have access to this resume");
        }
    }
}
