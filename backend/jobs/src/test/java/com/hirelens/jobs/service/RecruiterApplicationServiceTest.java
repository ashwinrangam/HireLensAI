package com.hirelens.jobs.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.employer.entity.Company;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.AddTagRequest;
import com.hirelens.jobs.dto.CreateNoteRequest;
import com.hirelens.jobs.dto.UpdateStageRequest;
import com.hirelens.jobs.entity.ApplicationTag;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.repository.ApplicationNoteRepository;
import com.hirelens.jobs.repository.ApplicationTagAssignmentRepository;
import com.hirelens.jobs.repository.JobApplicationRepository;
import com.hirelens.jobs.repository.PipelineStageHistoryRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecruiterApplicationServiceTest {

    @Mock private EmployerContextService employerContextService;
    @Mock private JobApplicationRepository jobApplicationRepository;
    @Mock private PipelineStageHistoryRepository pipelineStageHistoryRepository;
    @Mock private ApplicationNoteRepository applicationNoteRepository;
    @Mock private ApplicationTagAssignmentRepository applicationTagAssignmentRepository;

    @InjectMocks private RecruiterApplicationService recruiterApplicationService;

    private Employer employer;
    private JobApplication application;
    private AuthenticatedUser recruiter;

    @BeforeEach
    void setUp() {
        Company company = new Company();
        company.setId(10L);

        Job job = new Job();
        job.setId(50L);
        job.setCompany(company);

        application = new JobApplication();
        application.setId(100L);
        application.setJob(job);
        application.setStage(PipelineStage.APPLIED);

        employer = new Employer();
        employer.setId(20L);
        employer.setCompany(company);

        recruiter = new AuthenticatedUser(2L, "recruiter@hirelens.dev", Role.RECRUITER);
    }

    @Test
    void updateStagePersistsHistory() {
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(employerContextService.requireEmployerRole()).thenReturn(recruiter);
        when(jobApplicationRepository.findByIdWithJobAndCompany(100L))
                .thenReturn(Optional.of(application));
        when(jobApplicationRepository.save(application)).thenReturn(application);

        var response =
                recruiterApplicationService.updateStage(
                        100L, new UpdateStageRequest(PipelineStage.SCREENING));

        assertThat(response.stage()).isEqualTo(PipelineStage.SCREENING);
        assertThat(response.changedByUserId()).isEqualTo(2L);
        verify(pipelineStageHistoryRepository).save(any());
    }

    @Test
    void updateStageRejectsSameStage() {
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(employerContextService.requireEmployerRole()).thenReturn(recruiter);
        when(jobApplicationRepository.findByIdWithJobAndCompany(100L))
                .thenReturn(Optional.of(application));

        assertThatThrownBy(
                        () ->
                                recruiterApplicationService.updateStage(
                                        100L, new UpdateStageRequest(PipelineStage.APPLIED)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already in stage");
    }

    @Test
    void rejectsApplicationFromDifferentCompany() {
        Company otherCompany = new Company();
        otherCompany.setId(99L);
        employer.setCompany(otherCompany);

        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(jobApplicationRepository.findByIdWithJobAndCompany(100L))
                .thenReturn(Optional.of(application));

        assertThatThrownBy(() -> recruiterApplicationService.listNotes(100L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Application not found");
    }

    @Test
    void addNoteTrimsContent() {
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(employerContextService.requireEmployerRole()).thenReturn(recruiter);
        when(jobApplicationRepository.findByIdWithJobAndCompany(100L))
                .thenReturn(Optional.of(application));
        when(applicationNoteRepository.save(any()))
                .thenAnswer(
                        invocation -> {
                            var note = invocation.getArgument(0, com.hirelens.jobs.entity.ApplicationNote.class);
                            note.setId(1L);
                            return note;
                        });

        recruiterApplicationService.addNote(100L, new CreateNoteRequest("  Strong backend skills  "));

        ArgumentCaptor<com.hirelens.jobs.entity.ApplicationNote> captor =
                ArgumentCaptor.forClass(com.hirelens.jobs.entity.ApplicationNote.class);
        verify(applicationNoteRepository).save(captor.capture());
        assertThat(captor.getValue().getContent()).isEqualTo("Strong backend skills");
    }

    @Test
    void addTagRejectsDuplicate() {
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(employerContextService.requireEmployerRole()).thenReturn(recruiter);
        when(jobApplicationRepository.findByIdWithJobAndCompany(100L))
                .thenReturn(Optional.of(application));
        when(applicationTagAssignmentRepository.existsByApplication_IdAndEmployerIdAndTag(
                        100L, 20L, ApplicationTag.STRONG_MATCH))
                .thenReturn(true);

        assertThatThrownBy(
                        () ->
                                recruiterApplicationService.addTag(
                                        100L, new AddTagRequest(ApplicationTag.STRONG_MATCH)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already applied");
    }

    @Test
    void removeTagRequiresMatchingEmployerScope() {
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(jobApplicationRepository.findByIdWithJobAndCompany(100L))
                .thenReturn(Optional.of(application));
        when(applicationTagAssignmentRepository.findByIdAndApplication_IdAndEmployerId(5L, 100L, 20L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> recruiterApplicationService.removeTag(100L, 5L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Tag not found");
    }
}
