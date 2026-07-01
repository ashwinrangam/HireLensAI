package com.hirelens.jobs.service;

import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.model.PagedResponse;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.CandidateListItem;
import com.hirelens.jobs.dto.CandidateProfileSummary;
import com.hirelens.jobs.entity.ApplicationStatus;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.repository.JobApplicationRepository;
import com.hirelens.jobs.repository.JobApplicationSpecifications;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerCandidateService {

    private final EmployerContextService employerContextService;
    private final JobApplicationRepository applicationRepository;
    private final ResumeRepository resumeRepository;

    public EmployerCandidateService(
            EmployerContextService employerContextService,
            JobApplicationRepository applicationRepository,
            ResumeRepository resumeRepository) {
        this.employerContextService = employerContextService;
        this.applicationRepository = applicationRepository;
        this.resumeRepository = resumeRepository;
    }

    @Transactional(readOnly = true)
    public PagedResponse<CandidateListItem> listCandidates(
            Long jobId,
            ApplicationStatus status,
            PipelineStage stage,
            BigDecimal minMatchScore,
            int page,
            int size) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        Pageable pageable =
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        Page<JobApplication> applications =
                applicationRepository.findAll(
                        JobApplicationSpecifications.forEmployer(
                                employer.getId(), jobId, status, stage, minMatchScore),
                        pageable);
        return PagedResponse.from(applications.map(CandidateListItem::from));
    }

    @Transactional(readOnly = true)
    public CandidateProfileSummary getCandidateProfile(Long candidateId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        JobApplication application =
                applicationRepository
                        .findFirstByEmployerIdAndCandidateIdOrderByAppliedAtDesc(
                                employer.getId(), candidateId)
                        .orElseThrow(() -> new NotFoundException("Candidate not found"));
        return CandidateProfileSummary.from(
                application,
                resumeRepository.findByCandidateIdAndActiveTrue(candidateId));
    }
}
