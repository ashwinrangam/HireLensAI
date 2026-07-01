package com.hirelens.candidate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeFileType;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.exception.ResumeQueuePublishException;
import com.hirelens.candidate.queue.ResumeParsingJobMessage;
import com.hirelens.candidate.queue.ResumeParsingQueuePublisher;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.candidate.storage.ObjectStorageService;
import com.hirelens.candidate.storage.StoredObjectReference;
import com.hirelens.candidate.validation.ResumeUploadValidator;
import com.hirelens.candidate.validation.ResumeUploadValidator.ValidatedResumeFile;
import com.hirelens.common.exception.NotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock private ResumeRepository resumeRepository;
    @Mock private CandidateContextService candidateContextService;
    @Mock private ResumeUploadValidator uploadValidator;
    @Mock private ObjectStorageService objectStorageService;
    @Mock private ResumeParsingQueuePublisher parsingQueuePublisher;

    private ResumeStorageProperties properties;

    @InjectMocks private ResumeService resumeService;

    private Candidate candidate;

    @BeforeEach
    void setUp() {
        properties = new ResumeStorageProperties();
        properties.getParsing().setMaxPublishAttempts(2);
        resumeService =
                new ResumeService(
                        resumeRepository,
                        candidateContextService,
                        uploadValidator,
                        objectStorageService,
                        parsingQueuePublisher,
                        properties);

        candidate = new Candidate();
        candidate.setId(10L);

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
    void uploadResumeStoresMetadataAndPublishesParsingJob() throws Exception {
        MockMultipartFile file =
                new MockMultipartFile("file", "resume.pdf", "application/pdf", "pdf".getBytes());
        ValidatedResumeFile validated =
                new ValidatedResumeFile("resume.pdf", ResumeFileType.PDF, "application/pdf");

        when(candidateContextService.requireCurrentCandidate()).thenReturn(candidate);
        when(uploadValidator.validate(file)).thenReturn(validated);
        when(objectStorageService.upload(any(), any(), eq(3L), eq("application/pdf")))
                .thenReturn(new StoredObjectReference("resumes/10/key-resume.pdf", "loc"));
        when(resumeRepository.save(any(Resume.class)))
                .thenAnswer(
                        invocation -> {
                            Resume resume = invocation.getArgument(0);
                            resume.setId(99L);
                            return resume;
                        });

        var dto = resumeService.uploadResume(file);

        assertThat(dto.id()).isEqualTo(99L);
        assertThat(dto.parsedStatus()).isEqualTo(ResumeParsedStatus.PENDING);

        ArgumentCaptor<ResumeParsingJobMessage> messageCaptor =
                ArgumentCaptor.forClass(ResumeParsingJobMessage.class);
        verify(parsingQueuePublisher).publish(messageCaptor.capture());
        assertThat(messageCaptor.getValue().resumeId()).isEqualTo(99L);
        assertThat(messageCaptor.getValue().candidateId()).isEqualTo(10L);
    }

    @Test
    void uploadResumeRollsBackWhenQueuePublishFails() throws Exception {
        MockMultipartFile file =
                new MockMultipartFile("file", "resume.pdf", "application/pdf", "pdf".getBytes());
        ValidatedResumeFile validated =
                new ValidatedResumeFile("resume.pdf", ResumeFileType.PDF, "application/pdf");

        when(candidateContextService.requireCurrentCandidate()).thenReturn(candidate);
        when(uploadValidator.validate(file)).thenReturn(validated);
        when(objectStorageService.upload(any(), any(), eq(3L), eq("application/pdf")))
                .thenReturn(new StoredObjectReference("resumes/10/key-resume.pdf", "loc"));
        when(resumeRepository.save(any(Resume.class)))
                .thenAnswer(
                        invocation -> {
                            Resume resume = invocation.getArgument(0);
                            resume.setId(99L);
                            return resume;
                        });
        doThrow(new ResumeQueuePublishException("queue down"))
                .when(parsingQueuePublisher)
                .publish(any());

        assertThatThrownBy(() -> resumeService.uploadResume(file))
                .isInstanceOf(ResumeQueuePublishException.class);

        verify(objectStorageService).delete("resumes/10/key-resume.pdf");
        verify(resumeRepository).delete(any(Resume.class));
    }

    @Test
    void getResumeThrowsWhenNotFound() {
        when(candidateContextService.requireAuthenticatedUser())
                .thenReturn(new AuthenticatedUser(1L, "candidate@test.dev", Role.CANDIDATE));
        when(resumeRepository.findByIdAndActiveTrue(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> resumeService.getResume(5L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void listCurrentCandidateResumesReturnsActiveRecords() {
        Resume resume = new Resume();
        resume.setId(1L);
        resume.setCandidate(candidate);
        resume.setFileName("resume.pdf");
        resume.setFileUrl("resumes/10/resume.pdf");
        resume.setFileType(ResumeFileType.PDF);
        resume.setParsedStatus(ResumeParsedStatus.PENDING);
        resume.setUploadedAt(Instant.now());
        resume.setActive(true);

        when(candidateContextService.requireCurrentCandidate()).thenReturn(candidate);
        when(resumeRepository.findByCandidateIdAndActiveTrue(10L)).thenReturn(List.of(resume));

        var results = resumeService.listCurrentCandidateResumes();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).fileName()).isEqualTo("resume.pdf");
    }
}
