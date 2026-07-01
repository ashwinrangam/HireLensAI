package com.hirelens.candidate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.dto.CreateCandidateProfileRequest;
import com.hirelens.candidate.dto.UpdateCandidateProfileRequest;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.CandidateProfileStatus;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.NotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class CandidateProfileServiceTest {

    @Mock private CandidateRepository candidateRepository;
    @Mock private UserRepository userRepository;
    @Mock private CandidateContextService candidateContextService;

    @InjectMocks private CandidateProfileService profileService;

    private User authUser;

    @BeforeEach
    void setUp() {
        authUser = new User();
        authUser.setId(1L);
        authUser.setEmail("candidate@test.dev");
        authUser.setRole(Role.CANDIDATE);

        AuthenticatedUser user = new AuthenticatedUser(1L, "candidate@test.dev", Role.CANDIDATE);
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createProfileRejectsDuplicateActiveProfile() {
        when(candidateContextService.requireCandidateRole())
                .thenReturn(new AuthenticatedUser(1L, "candidate@test.dev", Role.CANDIDATE));
        when(candidateRepository.existsByUser_IdAndActiveTrue(1L)).thenReturn(true);

        CreateCandidateProfileRequest request =
                new CreateCandidateProfileRequest(
                        "Alex",
                        "Rivera",
                        "Engineer",
                        "Remote",
                        List.of("Java"),
                        "5 years",
                        CandidateProfileStatus.ACTIVE,
                        "alex@example.com",
                        "+1-555-0100");

        assertThatThrownBy(() -> profileService.createProfile(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createProfilePersistsNewCandidate() {
        when(candidateContextService.requireCandidateRole())
                .thenReturn(new AuthenticatedUser(1L, "candidate@test.dev", Role.CANDIDATE));
        when(candidateRepository.existsByUser_IdAndActiveTrue(1L)).thenReturn(false);
        when(candidateRepository.findByUser_Id(1L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(authUser));
        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(
                        invocation -> {
                            Candidate candidate = invocation.getArgument(0);
                            candidate.setId(10L);
                            return candidate;
                        });

        CreateCandidateProfileRequest request =
                new CreateCandidateProfileRequest(
                        "Alex",
                        "Rivera",
                        "Engineer",
                        "Remote",
                        List.of("Java"),
                        "5 years",
                        CandidateProfileStatus.ACTIVE,
                        "alex@example.com",
                        "+1-555-0100");

        var response = profileService.createProfile(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.firstName()).isEqualTo("Alex");
        assertThat(response.audit()).isNotNull();
        verify(candidateRepository).save(any(Candidate.class));
    }

    @Test
    void getMyProfileThrowsWhenMissing() {
        when(candidateContextService.requireActiveCandidateProfile())
                .thenThrow(new NotFoundException("Candidate profile not found"));

        assertThatThrownBy(() -> profileService.getMyProfile())
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateMyProfileUpdatesFields() {
        Candidate candidate = new Candidate();
        candidate.setId(10L);
        candidate.setUser(authUser);
        candidate.setFirstName("Old");
        candidate.setLastName("Name");
        candidate.setActive(true);

        when(candidateContextService.requireActiveCandidateProfile()).thenReturn(candidate);
        when(candidateRepository.save(candidate)).thenReturn(candidate);

        UpdateCandidateProfileRequest request =
                new UpdateCandidateProfileRequest(
                        "New",
                        "Name",
                        "Headline",
                        "Austin",
                        List.of("Spring"),
                        "Updated summary",
                        CandidateProfileStatus.ACTIVE,
                        "new@example.com",
                        "+1-555-0200");

        var response = profileService.updateMyProfile(request);

        assertThat(response.firstName()).isEqualTo("New");
        assertThat(response.location()).isEqualTo("Austin");
    }
}
