package com.hirelens.employer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.employer.dto.CompanyProfileRequest;
import com.hirelens.employer.dto.CreateEmployerProfileRequest;
import com.hirelens.employer.entity.Company;
import com.hirelens.employer.entity.CompanySize;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.entity.EmployerAccountStatus;
import com.hirelens.employer.repository.CompanyRepository;
import com.hirelens.employer.repository.EmployerRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployerProfileServiceTest {

    @Mock private EmployerRepository employerRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private UserRepository userRepository;
    @Mock private EmployerContextService employerContextService;

    @InjectMocks private EmployerProfileService profileService;

    @Test
    void createProfileRejectsDuplicateActiveProfile() {
        when(employerContextService.requireEmployerRole())
                .thenReturn(new AuthenticatedUser(2L, "employer@test.dev", Role.EMPLOYER_ADMIN));
        when(employerRepository.existsByUser_IdAndActiveTrue(2L)).thenReturn(true);

        CreateEmployerProfileRequest request =
                new CreateEmployerProfileRequest(
                        "Recruiter",
                        "HR",
                        "+1-555-0100",
                        new CompanyProfileRequest(
                                "Acme",
                                "https://acme.example.com",
                                "Technology",
                                CompanySize.MEDIUM,
                                "Remote",
                                "Hiring platform",
                                "https://acme.example.com/logo.png",
                                "hr@acme.example.com",
                                "+1-555-0200"));

        assertThatThrownBy(() -> profileService.createProfile(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createProfilePersistsEmployerAndCompany() {
        User authUser = new User();
        authUser.setId(2L);
        authUser.setEmail("employer@test.dev");
        authUser.setRole(Role.EMPLOYER_ADMIN);

        when(employerContextService.requireEmployerRole())
                .thenReturn(new AuthenticatedUser(2L, "employer@test.dev", Role.EMPLOYER_ADMIN));
        when(employerRepository.existsByUser_IdAndActiveTrue(2L)).thenReturn(false);
        when(employerRepository.findByUser_Id(2L)).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.of(authUser));
        when(companyRepository.save(any(Company.class)))
                .thenAnswer(
                        invocation -> {
                            Company company = invocation.getArgument(0);
                            company.setId(100L);
                            return company;
                        });
        when(employerRepository.save(any(Employer.class)))
                .thenAnswer(
                        invocation -> {
                            Employer employer = invocation.getArgument(0);
                            employer.setId(20L);
                            return employer;
                        });

        CreateEmployerProfileRequest request =
                new CreateEmployerProfileRequest(
                        "Recruiter",
                        "HR",
                        "+1-555-0100",
                        new CompanyProfileRequest(
                                "Acme",
                                "https://acme.example.com",
                                "Technology",
                                CompanySize.MEDIUM,
                                "Remote",
                                "Hiring platform",
                                "https://acme.example.com/logo.png",
                                "hr@acme.example.com",
                                "+1-555-0200"));

        var response = profileService.createProfile(request);

        assertThat(response.id()).isEqualTo(20L);
        assertThat(response.company().name()).isEqualTo("Acme");
        assertThat(response.accountStatus()).isEqualTo(EmployerAccountStatus.PENDING);
        verify(companyRepository).save(any(Company.class));
        verify(employerRepository).save(any(Employer.class));
    }
}
