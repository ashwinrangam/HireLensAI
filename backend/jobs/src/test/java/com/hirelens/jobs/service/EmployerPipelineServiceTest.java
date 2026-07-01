package com.hirelens.jobs.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.ApplicationStageResponse;
import com.hirelens.jobs.dto.UpdateStageRequest;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.repository.JobApplicationRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployerPipelineServiceTest {

    @Mock private EmployerContextService employerContextService;
    @Mock private JobApplicationRepository applicationRepository;
    @Mock private RecruiterApplicationService recruiterApplicationService;

    @InjectMocks private EmployerPipelineService pipelineService;

    @Test
    void updateStageDelegatesToRecruiterApplicationService() {
        Instant changedAt = Instant.parse("2026-06-30T12:00:00Z");
        when(recruiterApplicationService.updateStage(1L, new UpdateStageRequest(PipelineStage.SCREENING)))
                .thenReturn(
                        new ApplicationStageResponse(
                                1L,
                                PipelineStage.APPLIED,
                                PipelineStage.SCREENING,
                                changedAt,
                                99L));

        var response =
                pipelineService.updateStage(1L, new UpdateStageRequest(PipelineStage.SCREENING));

        assertThat(response.previousStage()).isEqualTo(PipelineStage.APPLIED);
        assertThat(response.newStage()).isEqualTo(PipelineStage.SCREENING);
        assertThat(response.changedAt()).isEqualTo(changedAt);
    }
}
