package com.hirelens.jobs.service;

import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.AddTagRequest;
import com.hirelens.jobs.dto.ApplicationStageResponse;
import com.hirelens.jobs.dto.CreateNoteRequest;
import com.hirelens.jobs.dto.NoteResponse;
import com.hirelens.jobs.dto.TagResponse;
import com.hirelens.jobs.dto.UpdateStageRequest;
import com.hirelens.jobs.entity.ApplicationNote;
import com.hirelens.jobs.entity.ApplicationTagAssignment;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.entity.PipelineStageHistory;
import com.hirelens.jobs.repository.ApplicationNoteRepository;
import com.hirelens.jobs.repository.ApplicationTagAssignmentRepository;
import com.hirelens.jobs.repository.JobApplicationRepository;
import com.hirelens.jobs.repository.PipelineStageHistoryRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecruiterApplicationService {

    private final EmployerContextService employerContextService;
    private final JobApplicationRepository jobApplicationRepository;
    private final PipelineStageHistoryRepository pipelineStageHistoryRepository;
    private final ApplicationNoteRepository applicationNoteRepository;
    private final ApplicationTagAssignmentRepository applicationTagAssignmentRepository;

    public RecruiterApplicationService(
            EmployerContextService employerContextService,
            JobApplicationRepository jobApplicationRepository,
            PipelineStageHistoryRepository pipelineStageHistoryRepository,
            ApplicationNoteRepository applicationNoteRepository,
            ApplicationTagAssignmentRepository applicationTagAssignmentRepository) {
        this.employerContextService = employerContextService;
        this.jobApplicationRepository = jobApplicationRepository;
        this.pipelineStageHistoryRepository = pipelineStageHistoryRepository;
        this.applicationNoteRepository = applicationNoteRepository;
        this.applicationTagAssignmentRepository = applicationTagAssignmentRepository;
    }

    @Transactional
    public ApplicationStageResponse updateStage(Long applicationId, UpdateStageRequest request) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        AuthenticatedUser user = employerContextService.requireEmployerRole();
        JobApplication application = requireEmployerApplication(applicationId, employer);

        PipelineStage previousStage = application.getStage();
        PipelineStage newStage = request.stage();
        if (previousStage == newStage) {
            throw new BusinessException("Application is already in stage " + newStage);
        }

        application.setStage(newStage);
        jobApplicationRepository.save(application);

        Instant changedAt = Instant.now();
        PipelineStageHistory history = new PipelineStageHistory();
        history.setApplication(application);
        history.setPreviousStage(previousStage);
        history.setNewStage(newStage);
        history.setChangedBy(user.getId());
        history.setChangedAt(changedAt);
        pipelineStageHistoryRepository.save(history);

        return new ApplicationStageResponse(
                applicationId, previousStage, newStage, changedAt, user.getId());
    }

    @Transactional
    public NoteResponse addNote(Long applicationId, CreateNoteRequest request) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        AuthenticatedUser user = employerContextService.requireEmployerRole();
        JobApplication application = requireEmployerApplication(applicationId, employer);

        ApplicationNote note = new ApplicationNote();
        note.setApplication(application);
        note.setEmployerId(employer.getId());
        note.setAuthorUserId(user.getId());
        note.setContent(request.content().trim());
        note.setCreatedAt(Instant.now());

        return NoteResponse.from(applicationNoteRepository.save(note));
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> listNotes(Long applicationId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        requireEmployerApplication(applicationId, employer);

        return applicationNoteRepository
                .findByApplication_IdAndEmployerIdOrderByCreatedAtDesc(applicationId, employer.getId())
                .stream()
                .map(NoteResponse::from)
                .toList();
    }

    @Transactional
    public TagResponse addTag(Long applicationId, AddTagRequest request) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        AuthenticatedUser user = employerContextService.requireEmployerRole();
        JobApplication application = requireEmployerApplication(applicationId, employer);

        if (applicationTagAssignmentRepository.existsByApplication_IdAndEmployerIdAndTag(
                applicationId, employer.getId(), request.tag())) {
            throw new BusinessException("Tag already applied to this application");
        }

        ApplicationTagAssignment assignment = new ApplicationTagAssignment();
        assignment.setApplication(application);
        assignment.setEmployerId(employer.getId());
        assignment.setTag(request.tag());
        assignment.setCreatedAt(Instant.now());
        assignment.setCreatedBy(user.getId());

        return TagResponse.from(applicationTagAssignmentRepository.save(assignment));
    }

    @Transactional
    public void removeTag(Long applicationId, Long tagId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        requireEmployerApplication(applicationId, employer);

        ApplicationTagAssignment assignment =
                applicationTagAssignmentRepository
                        .findByIdAndApplication_IdAndEmployerId(tagId, applicationId, employer.getId())
                        .orElseThrow(() -> new NotFoundException("Tag not found"));

        applicationTagAssignmentRepository.delete(assignment);
    }

    JobApplication requireEmployerApplication(Long applicationId, Employer employer) {
        JobApplication application =
                jobApplicationRepository
                        .findByIdWithJobAndCompany(applicationId)
                        .orElseThrow(() -> new NotFoundException("Application not found"));

        if (!application.getJob().getCompany().getId().equals(employer.getCompany().getId())) {
            throw new NotFoundException("Application not found");
        }

        Job job = application.getJob();
        if (job.getEmployerId() != null && !job.getEmployerId().equals(employer.getId())) {
            throw new NotFoundException("Application not found");
        }

        return application;
    }
}
