package com.hirelens.app.employer;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class RecruiterApplicationIntegrationTest {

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
    void recruiterActionsFlowWorks() throws Exception {
        String employerToken = signupEmployerAndCreateProfile();
        long jobId = createJob(employerToken);
        Employer employer = employerRepository.findAll().get(0);
        Candidate candidate = seedCandidate();
        JobApplication application = seedApplication(jobId, employer.getId(), candidate.getId());

        mockMvc.perform(
                        patch("/api/employer/applications/" + application.getId() + "/stage")
                                .contentType(APPLICATION_JSON)
                                .content("{\"stage\": \"SCREENING\"}")
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.stage").value("SCREENING"))
                .andExpect(jsonPath("$.data.previousStage").value("APPLIED"))
                .andExpect(jsonPath("$.data.changedByUserId").isNumber());

        assert historyRepository.findByApplicationIdOrderByChangedAtDesc(application.getId())
                .stream()
                .anyMatch(entry -> entry.getNewStage() == PipelineStage.SCREENING);

        mockMvc.perform(
                        patch("/api/employer/pipeline/" + application.getId() + "/stage")
                                .contentType(APPLICATION_JSON)
                                .content("{\"stage\": \"INTERVIEW\"}")
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.newStage").value("INTERVIEW"));

        mockMvc.perform(
                        post("/api/employer/applications/" + application.getId() + "/notes")
                                .contentType(APPLICATION_JSON)
                                .content("{\"content\": \"Great systems design interview\"}")
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.content").value("Great systems design interview"));

        mockMvc.perform(
                        get("/api/employer/applications/" + application.getId() + "/notes")
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].authorUserId").isNumber());

        MvcResult tagResult =
                mockMvc.perform(
                                post("/api/employer/applications/" + application.getId() + "/tags")
                                        .contentType(APPLICATION_JSON)
                                        .content("{\"tag\": \"STRONG_MATCH\"}")
                                        .header("Authorization", "Bearer " + employerToken))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.data.tag").value("STRONG_MATCH"))
                        .andReturn();

        long tagId =
                objectMapper
                        .readTree(tagResult.getResponse().getContentAsString())
                        .path("data")
                        .path("id")
                        .asLong();

        mockMvc.perform(
                        delete(
                                        "/api/employer/applications/"
                                                + application.getId()
                                                + "/tags/"
                                                + tagId)
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void deniesCandidateAccessToRecruiterActions() throws Exception {
        String employerToken = signupEmployerAndCreateProfile();
        long jobId = createJob(employerToken);
        Employer employer = employerRepository.findAll().get(0);
        JobApplication application =
                seedApplication(jobId, employer.getId(), seedCandidate().getId());

        String candidateToken = signupCandidateAndGetAccessToken();

        mockMvc.perform(
                        patch("/api/employer/applications/" + application.getId() + "/stage")
                                .contentType(APPLICATION_JSON)
                                .content("{\"stage\": \"SCREENING\"}")
                                .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsBlankNoteContent() throws Exception {
        String employerToken = signupEmployerAndCreateProfile();
        long jobId = createJob(employerToken);
        Employer employer = employerRepository.findAll().get(0);
        JobApplication application =
                seedApplication(jobId, employer.getId(), seedCandidate().getId());

        mockMvc.perform(
                        post("/api/employer/applications/" + application.getId() + "/notes")
                                .contentType(APPLICATION_JSON)
                                .content("{\"content\": \"   \"}")
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isUnprocessableEntity());
    }

    private long createJob(String employerToken) throws Exception {
        MvcResult result =
                mockMvc.perform(
                                post("/api/employer/jobs")
                                        .contentType(APPLICATION_JSON)
                                        .content(
                                                """
                                                {
                                                  "title": "Senior Backend Engineer",
                                                  "location": "Remote",
                                                  "description": "Build and maintain backend services for the hiring platform.",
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
        String token = signupAndGetAccessToken("recruiter-flow@hirelens.dev", "EMPLOYER_ADMIN");

        mockMvc.perform(
                        post("/api/employers/profile")
                                .contentType(APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "jobTitle": "Lead Recruiter",
                                          "company": {
                                            "name": "Recruiter Actions Co",
                                            "website": "https://recruiter-actions.example.com"
                                          }
                                        }
                                        """)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        return token;
    }

    private String signupCandidateAndGetAccessToken() throws Exception {
        return signupAndGetAccessToken("candidate-actions@hirelens.dev", "CANDIDATE");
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

    private Candidate seedCandidate() {
        User user = new User();
        user.setEmail("recruiter-applicant-" + System.nanoTime() + "@hirelens.dev");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(Role.CANDIDATE);
        userRepository.save(user);

        Candidate candidate = new Candidate();
        candidate.setUser(user);
        candidate.setFirstName("Jamie");
        candidate.setLastName("Lee");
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
        application.setMatchScore(new BigDecimal("82.00"));
        return applicationRepository.save(application);
    }
}
