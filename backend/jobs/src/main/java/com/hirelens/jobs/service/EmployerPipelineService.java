package com.hirelens.jobs.service;

import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.ApplicationStageResponse;
import com.hirelens.jobs.dto.PipelineApplicationItem;
import com.hirelens.jobs.dto.PipelineResponse;
import com.hirelens.jobs.dto.PipelineStageGroup;
import com.hirelens.jobs.dto.StageChangeResponse;
import com.hirelens.jobs.dto.UpdateStageRequest;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.repository.JobApplicationRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerPipelineService {

    private final EmployerContextService employerContextService;
    private final JobApplicationRepository applicationRepository;
    private final RecruiterApplicationService recruiterApplicationService;

    public EmployerPipelineService(
            EmployerContextService employerContextService,
            JobApplicationRepository applicationRepository,
            RecruiterApplicationService recruiterApplicationService) {
        this.employerContextService = employerContextService;
        this.applicationRepository = applicationRepository;
        this.recruiterApplicationService = recruiterApplicationService;
    }

    @Transactional(readOnly = true)
    public PipelineResponse getPipeline(Long jobId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        List<JobApplication> applications =
                applicationRepository.findByEmployerIdOrderByAppliedAtDesc(employer.getId());
        if (jobId != null) {
            applications =
                    applications.stream()
                            .filter(app -> app.getJob().getId().equals(jobId))
                            .toList();
        }
        Map<PipelineStage, List<PipelineApplicationItem>> grouped =
                applications.stream()
                        .map(PipelineApplicationItem::from)
                        .collect(Collectors.groupingBy(PipelineApplicationItem::stage));
        List<PipelineStageGroup> stages =
                Arrays.stream(PipelineStage.values())
                        .map(
                                stage ->
                                        new PipelineStageGroup(
                                                stage,
                                                grouped.getOrDefault(stage, List.of())))
                        .toList();
        return new PipelineResponse(stages);
    }

    @Transactional
    public StageChangeResponse updateStage(Long applicationId, UpdateStageRequest request) {
        ApplicationStageResponse response =
                recruiterApplicationService.updateStage(applicationId, request);
        return new StageChangeResponse(
                response.applicationId(),
                response.previousStage(),
                response.stage(),
                response.changedAt());
    }
}
