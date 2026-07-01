package com.hirelens.app.employer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.app.HireLensApplication;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.parsing.SampleResumeFiles;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.repository.JobApplicationRepository;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.jobs.service.AiSummaryConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = HireLensApplication.class)
@AutoConfigureMockMvc
@Transactional
class ApplicationAiSummaryIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JobRepository jobRepository;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private JobApplicationRepository jobApplicationRepository;

    @Test
    void employerCanGenerateAndFetchAiSummary() throws Exception {
        String employerToken = signupEmployerAndCreateProfile();
        Long jobId = createJob(employerToken);
        Long candidateId = signupCandidateCreateProfileAndResume();
        Long applicationId = seedApplication(jobId, candidateId);

        mockMvc.perform(
                        post("/api/employer/applications/{applicationId}/ai-summary/generate", applicationId)
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.fitScore").isNumber())
                .andExpect(jsonPath("$.data.strengths").isArray())
                .andExpect(jsonPath("$.data.gaps").isArray())
                .andExpect(jsonPath("$.data.scoreBreakdown.skills").isNumber())
                .andExpect(jsonPath("$.data.decisionSupportDisclaimer")
                        .value(AiSummaryConstants.DECISION_SUPPORT_DISCLAIMER))
                .andExpect(jsonPath("$.data.stale").value(false));

        mockMvc.perform(
                        get("/api/employer/applications/{applicationId}/ai-summary", applicationId)
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.version").value(1))
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.strengths[0].category").exists())
                .andExpect(jsonPath("$.data.gaps[0].category").exists());

        MvcResult regenerateResult =
                mockMvc.perform(
                                post(
                                                "/api/employer/applications/{applicationId}/ai-summary/regenerate",
                                                applicationId)
                                        .header("Authorization", "Bearer " + employerToken))
                        .andExpect(status().isCreated())
                        .andReturn();

        int version =
                objectMapper
                        .readTree(regenerateResult.getResponse().getContentAsString())
                        .path("data")
                        .path("version")
                        .asInt();
        assertThat(version).isEqualTo(2);
    }

    private Long seedApplication(Long jobId, Long candidateId) throws Exception {
        var job = jobRepository.findById(jobId).orElseThrow();
        var candidate = candidateRepository.findById(candidateId).orElseThrow();
        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setEmployerId(job.getEmployerId());
        application.setStage(PipelineStage.APPLIED);
        application.setStatus(com.hirelens.jobs.entity.ApplicationStatus.ACTIVE);
        return jobApplicationRepository.save(application).getId();
    }

    private Long createJob(String employerToken) throws Exception {
        MvcResult result =
                mockMvc.perform(
                                post("/api/employers/jobs")
                                        .contentType(APPLICATION_JSON)
                                        .content(
                                                """
                                                {
                                                  "title": "Senior Java Engineer",
                                                  "location": "Remote",
                                                  "description": "Build cloud fintech services with Java and Spring Boot.",
                                                  "skills": ["Java", "Spring Boot", "Kafka"],
                                                  "employmentType": "FULL_TIME",
                                                  "remoteStatus": "REMOTE",
                                                  "status": "ACTIVE"
                                                }
                                                """)
                                        .header("Authorization", "Bearer " + employerToken))
                        .andExpect(status().isCreated())
                        .andReturn();

        return objectMapper
                .readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("id")
                .asLong();
    }

    private String signupEmployerAndCreateProfile() throws Exception {
        String token = signupAndGetAccessToken("ai-summary-employer@hirelens.dev", "EMPLOYER_ADMIN");

        mockMvc.perform(
                        post("/api/employers/profile")
                                .contentType(APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "jobTitle": "Head of Talent",
                                          "company": {
                                            "name": "Summary Labs",
                                            "website": "https://summary.dev"
                                          }
                                        }
                                        """)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        return token;
    }

    private Long signupCandidateCreateProfileAndResume() throws Exception {
        String token = signupAndGetAccessToken("ai-summary-candidate@hirelens.dev", "CANDIDATE");

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "firstName": "Alex",
                                          "lastName": "Rivera",
                                          "headline": "Backend Engineer",
                                          "location": "Remote",
                                          "skills": ["Java", "Spring Boot"],
                                          "experienceSummary": "5 years building backend APIs in fintech.",
                                          "profileStatus": "ACTIVE"
                                        }
                                        """)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        Long candidateId =
                candidateRepository.findAll().stream()
                        .filter(candidate -> "Alex".equals(candidate.getFirstName()))
                        .map(Candidate::getId)
                        .findFirst()
                        .orElseThrow();

        MockMultipartFile resumeFile =
                new MockMultipartFile(
                        "file", "alex.pdf", "application/pdf", SampleResumeFiles.textBasedPdf());

        mockMvc.perform(
                        multipart("/api/candidates/resumes/upload")
                                .file(resumeFile)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        return candidateId;
    }

    private String signupAndGetAccessToken(String email, String role) throws Exception {
        MvcResult signupResult =
                mockMvc.perform(
                                post("/api/auth/signup")
                                        .contentType(APPLICATION_JSON)
                                        .content(
                                                """
                                                {
                                                  "email": "%s",
                                                  "password": "password123",
                                                  "role": "%s"
                                                }
                                                """
                                                        .formatted(email, role)))
                        .andExpect(status().isCreated())
                        .andReturn();

        return objectMapper
                .readTree(signupResult.getResponse().getContentAsString())
                .path("data")
                .path("accessToken")
                .asText();
    }
}
