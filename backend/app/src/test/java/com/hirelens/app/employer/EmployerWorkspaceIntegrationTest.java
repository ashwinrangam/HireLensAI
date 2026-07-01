package com.hirelens.app.employer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.CandidateProfileStatus;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.repository.EmployerRepository;
import com.hirelens.jobs.entity.ApplicationStatus;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.repository.JobApplicationRepository;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.jobs.repository.PipelineStageHistoryRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmployerWorkspaceIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EmployerRepository employerRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private JobApplicationRepository applicationRepository;
    @Autowired private PipelineStageHistoryRepository historyRepository;

    @Test
    void employerWorkspaceJobCandidatePipelineFlow() throws Exception {
        String accessToken = signupEmployerAndCreateProfile();

        String createJobBody =
                """
                {
                  "title": "Platform Engineer",
                  "location": "Remote",
                  "description": "Build hiring platform services.",
                  "skills": ["Java", "Spring"],
                  "employmentType": "FULL_TIME",
                  "remoteStatus": "REMOTE",
                  "status": "ACTIVE"
                }
                """;

        MvcResult createJobResult =
                mockMvc.perform(
                                post("/api/employer/jobs")
                                        .contentType(APPLICATION_JSON)
                                        .content(createJobBody)
                                        .header("Authorization", "Bearer " + accessToken))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.data.title").value("Platform Engineer"))
                        .andReturn();

        long jobId =
                objectMapper
                        .readTree(createJobResult.getResponse().getContentAsString())
                        .path("data")
                        .path("id")
                        .asLong();

        mockMvc.perform(
                        get("/api/employer/jobs")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.jobs.content[0].id").value(jobId));

        String updateJobBody =
                """
                {
                  "title": "Senior Platform Engineer",
                  "location": "Remote",
                  "description": "Lead platform services.",
                  "skills": ["Java"],
                  "employmentType": "FULL_TIME",
                  "remoteStatus": "REMOTE",
                  "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                        put("/api/employer/jobs/" + jobId)
                                .contentType(APPLICATION_JSON)
                                .content(updateJobBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Senior Platform Engineer"));

        Employer employer = employerRepository.findAll().get(0);
        Candidate candidate = seedCandidate();
        JobApplication application = seedApplication(jobId, employer.getId(), candidate.getId());

        mockMvc.perform(
                        get("/api/employer/candidates")
                                .param("jobId", String.valueOf(jobId))
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].candidateId").value(candidate.getId()))
                .andExpect(jsonPath("$.data.content[0].matchScore").value(87.5));

        mockMvc.perform(
                        get("/api/employer/candidates/" + candidate.getId())
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Alex"))
                .andExpect(jsonPath("$.data.stage").value("APPLIED"));

        mockMvc.perform(
                        get("/api/employer/pipeline")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.stages[0].stage").value("APPLIED"))
                .andExpect(jsonPath("$.data.stages[0].applications[0].applicationId")
                        .value(application.getId()));

        String stageBody = """
                { "stage": "INTERVIEW" }
                """;

        mockMvc.perform(
                        patch("/api/employer/pipeline/" + application.getId() + "/stage")
                                .contentType(APPLICATION_JSON)
                                .content(stageBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.newStage").value("INTERVIEW"));

        assertThat(historyRepository.findByApplicationIdOrderByChangedAtDesc(application.getId()))
                .hasSize(1);

        mockMvc.perform(
                        patch("/api/employer/jobs/" + jobId + "/close")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));
    }

    private String signupEmployerAndCreateProfile() throws Exception {
        String accessToken = signupEmployerAndGetAccessToken();

        String profileBody =
                """
                {
                  "jobTitle": "Head of Talent",
                  "department": "HR",
                  "company": {
                    "name": "Workspace Labs",
                    "website": "https://workspace.dev"
                  }
                }
                """;

        mockMvc.perform(
                        post("/api/employers/profile")
                                .contentType(APPLICATION_JSON)
                                .content(profileBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated());

        return accessToken;
    }

    private String signupEmployerAndGetAccessToken() throws Exception {
        String signupBody =
                """
                {
                  "email": "workspace-employer@hirelens.dev",
                  "password": "password123",
                  "role": "EMPLOYER_ADMIN"
                }
                """;

        MvcResult signupResult =
                mockMvc.perform(
                                post("/api/auth/signup")
                                        .contentType(APPLICATION_JSON)
                                        .content(signupBody))
                        .andExpect(status().isCreated())
                        .andReturn();

        return objectMapper
                .readTree(signupResult.getResponse().getContentAsString())
                .path("data")
                .path("accessToken")
                .asText();
    }

    private Candidate seedCandidate() {
        User user = new User();
        user.setEmail("workspace-candidate@hirelens.dev");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(Role.CANDIDATE);
        userRepository.save(user);

        Candidate candidate = new Candidate();
        candidate.setUser(user);
        candidate.setFirstName("Alex");
        candidate.setLastName("Rivera");
        candidate.setHeadline("Backend engineer");
        candidate.setProfileStatus(CandidateProfileStatus.ACTIVE);
        candidate.setActive(true);
        return candidateRepository.save(candidate);
    }

    private JobApplication seedApplication(long jobId, long employerId, long candidateId) {
        Job job = jobRepository.findById(jobId).orElseThrow();
        Candidate candidate = candidateRepository.findById(candidateId).orElseThrow();
        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setEmployerId(employerId);
        application.setStage(PipelineStage.APPLIED);
        application.setStatus(ApplicationStatus.ACTIVE);
        application.setMatchScore(new BigDecimal("87.50"));
        return applicationRepository.save(application);
    }
}
