package com.hirelens.employer.service;

import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.common.dto.AuditMetadataDto;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.employer.dto.CompanyProfileRequest;
import com.hirelens.employer.dto.CompanyProfileResponse;
import com.hirelens.employer.dto.CreateEmployerProfileRequest;
import com.hirelens.employer.dto.EmployerProfileResponse;
import com.hirelens.employer.dto.UpdateEmployerProfileRequest;
import com.hirelens.employer.entity.Company;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.entity.EmployerAccountStatus;
import com.hirelens.employer.repository.CompanyRepository;
import com.hirelens.employer.repository.EmployerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerProfileService {

    private final EmployerRepository employerRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final EmployerContextService employerContextService;

    public EmployerProfileService(
            EmployerRepository employerRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            EmployerContextService employerContextService) {
        this.employerRepository = employerRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.employerContextService = employerContextService;
    }

    @Transactional
    public EmployerProfileResponse createProfile(CreateEmployerProfileRequest request) {
        AuthenticatedUser user = employerContextService.requireEmployerRole();

        if (employerRepository.existsByUser_IdAndActiveTrue(user.getId())) {
            throw new BusinessException("Employer profile already exists");
        }

        User authUser =
                userRepository
                        .findById(user.getId())
                        .orElseThrow(() -> new NotFoundException("User not found"));

        Employer employer =
                employerRepository
                        .findByUser_Id(user.getId())
                        .filter(existing -> !existing.isActive())
                        .orElseGet(Employer::new);

        Company company = employer.getCompany() != null ? employer.getCompany() : new Company();
        applyCompanyFields(company, request.company());
        company = companyRepository.save(company);

        employer.setUser(authUser);
        employer.setCompany(company);
        employer.setJobTitle(trimToNull(request.jobTitle()));
        employer.setDepartment(trimToNull(request.department()));
        employer.setPhone(trimToNull(request.phone()));
        employer.setAccountStatus(EmployerAccountStatus.PENDING);
        employer.setActive(true);

        return toResponse(employerRepository.save(employer));
    }

    @Transactional(readOnly = true)
    public EmployerProfileResponse getMyProfile() {
        return toResponse(employerContextService.requireActiveEmployerProfile());
    }

    @Transactional
    public EmployerProfileResponse updateMyProfile(UpdateEmployerProfileRequest request) {
        Employer employer = employerContextService.requireActiveEmployerProfile();

        Company company = employer.getCompany();
        applyCompanyFields(company, request.company());
        companyRepository.save(company);

        employer.setJobTitle(trimToNull(request.jobTitle()));
        employer.setDepartment(trimToNull(request.department()));
        employer.setPhone(trimToNull(request.phone()));
        if (request.accountStatus() != null) {
            employer.setAccountStatus(request.accountStatus());
        }

        return toResponse(employerRepository.save(employer));
    }

    @Transactional
    public void deactivateMyProfile() {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        employer.setActive(false);
        employerRepository.save(employer);
    }

    private void applyCompanyFields(Company company, CompanyProfileRequest request) {
        company.setName(request.name().trim());
        company.setWebsite(trimToNull(request.website()));
        company.setIndustry(trimToNull(request.industry()));
        company.setCompanySize(request.companySize());
        company.setLocation(trimToNull(request.location()));
        company.setDescription(trimToNull(request.description()));
        company.setLogoUrl(trimToNull(request.logoUrl()));
        company.setContactEmail(trimToNull(request.contactEmail()));
        company.setPhone(trimToNull(request.phone()));
    }

    private EmployerProfileResponse toResponse(Employer employer) {
        Company company = employer.getCompany();
        return new EmployerProfileResponse(
                employer.getId(),
                employer.getUser().getId(),
                employer.getUser().getEmail(),
                employer.getJobTitle(),
                employer.getDepartment(),
                employer.getPhone(),
                employer.getAccountStatus(),
                employer.isActive(),
                new CompanyProfileResponse(
                        company.getId(),
                        company.getName(),
                        company.getWebsite(),
                        company.getIndustry(),
                        company.getCompanySize(),
                        company.getLocation(),
                        company.getDescription(),
                        company.getLogoUrl(),
                        company.getContactEmail(),
                        company.getPhone(),
                        toAudit(company)),
                toAudit(employer));
    }

    private AuditMetadataDto toAudit(com.hirelens.common.entity.AuditableEntity entity) {
        return new AuditMetadataDto(
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedBy());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
