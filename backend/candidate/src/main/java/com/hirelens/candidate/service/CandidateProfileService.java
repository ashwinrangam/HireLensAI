package com.hirelens.candidate.service;

import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.dto.CandidateProfileResponse;
import com.hirelens.candidate.dto.CreateCandidateProfileRequest;
import com.hirelens.candidate.dto.UpdateCandidateProfileRequest;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.CandidateProfileStatus;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.common.dto.AuditMetadataDto;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.NotFoundException;
import java.util.ArrayList;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateProfileService {

    private final CandidateRepository candidateRepository;
    private final UserRepository userRepository;
    private final CandidateContextService candidateContextService;

    public CandidateProfileService(
            CandidateRepository candidateRepository,
            UserRepository userRepository,
            CandidateContextService candidateContextService) {
        this.candidateRepository = candidateRepository;
        this.userRepository = userRepository;
        this.candidateContextService = candidateContextService;
    }

    @Transactional
    public CandidateProfileResponse createProfile(CreateCandidateProfileRequest request) {
        AuthenticatedUser user = candidateContextService.requireCandidateRole();

        if (candidateRepository.existsByUser_IdAndActiveTrue(user.getId())) {
            throw new BusinessException("Candidate profile already exists");
        }

        User authUser =
                userRepository
                        .findById(user.getId())
                        .orElseThrow(() -> new NotFoundException("User not found"));

        Candidate candidate =
                candidateRepository
                        .findByUser_Id(user.getId())
                        .filter(existing -> !existing.isActive())
                        .orElseGet(Candidate::new);

        candidate.setUser(authUser);
        applyProfileFields(candidate, request);
        candidate.setActive(true);

        return toResponse(candidateRepository.save(candidate));
    }

    @Transactional(readOnly = true)
    public CandidateProfileResponse getMyProfile() {
        return toResponse(candidateContextService.requireActiveCandidateProfile());
    }

    @Transactional
    public CandidateProfileResponse updateMyProfile(UpdateCandidateProfileRequest request) {
        Candidate candidate = candidateContextService.requireActiveCandidateProfile();
        applyProfileFields(candidate, request);
        return toResponse(candidateRepository.save(candidate));
    }

    @Transactional
    public void deactivateMyProfile() {
        Candidate candidate = candidateContextService.requireActiveCandidateProfile();
        candidate.setActive(false);
        candidateRepository.save(candidate);
    }

    private void applyProfileFields(Candidate candidate, CreateCandidateProfileRequest request) {
        candidate.setFirstName(request.firstName().trim());
        candidate.setLastName(request.lastName().trim());
        candidate.setHeadline(trimToNull(request.headline()));
        candidate.setLocation(trimToNull(request.location()));
        candidate.setExperienceSummary(trimToNull(request.experienceSummary()));
        candidate.setContactEmail(trimToNull(request.contactEmail()));
        candidate.setPhone(trimToNull(request.phone()));
        candidate.setProfileStatus(
                request.profileStatus() != null
                        ? request.profileStatus()
                        : CandidateProfileStatus.ACTIVE);
        candidate.setSkills(
                request.skills() != null ? new ArrayList<>(request.skills()) : new ArrayList<>());
    }

    private void applyProfileFields(Candidate candidate, UpdateCandidateProfileRequest request) {
        candidate.setFirstName(request.firstName().trim());
        candidate.setLastName(request.lastName().trim());
        candidate.setHeadline(trimToNull(request.headline()));
        candidate.setLocation(trimToNull(request.location()));
        candidate.setExperienceSummary(trimToNull(request.experienceSummary()));
        candidate.setContactEmail(trimToNull(request.contactEmail()));
        candidate.setPhone(trimToNull(request.phone()));
        if (request.profileStatus() != null) {
            candidate.setProfileStatus(request.profileStatus());
        }
        if (request.skills() != null) {
            candidate.setSkills(new ArrayList<>(request.skills()));
        }
    }

    private CandidateProfileResponse toResponse(Candidate candidate) {
        return new CandidateProfileResponse(
                candidate.getId(),
                candidate.getUser().getId(),
                candidate.getUser().getEmail(),
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getHeadline(),
                candidate.getLocation(),
                candidate.getSkills(),
                candidate.getExperienceSummary(),
                candidate.getProfileStatus(),
                candidate.getContactEmail(),
                candidate.getPhone(),
                candidate.isActive(),
                toAudit(candidate));
    }

    private AuditMetadataDto toAudit(Candidate candidate) {
        return new AuditMetadataDto(
                candidate.getCreatedAt(),
                candidate.getUpdatedAt(),
                candidate.getCreatedBy(),
                candidate.getUpdatedBy());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
