package com.hirelens.app.matching;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.employer.repository.EmployerRepository;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import com.hirelens.jobs.repository.JobApplicationRepository;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.search.matching.explanation.MatchExplanationGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MatchExplanationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private JobApplicationRepository jobApplicationRepository;
    @Autowired private EmployerRepository employerRepository;

    @Test
    void candidateJobExplanationReturnsBreakdownAndDisclaimer() throws Exception {
        String candidateToken = signupCandidateWithProfile();
        String employerToken = signupEmployerWithProfile();
        Long jobId = createEmployerJob(employerToken);

        mockMvc.perform(
                        get("/api/matching/jobs/" + jobId + "/explanation")
                                .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalScore").isNumber())
                .andExpect(jsonPath("$.data.scoreBreakdown.skills").isNumber())
                .andExpect(jsonPath("$.data.disclaimer").value(MatchExplanationGenerator.DISCLAIMER))
                .andExpect(jsonPath("$.data.audience").value("CANDIDATE"))
                .andExpect(jsonPath("$.data.narrativeSummary").isNotEmpty());
    }

    @Test
    void postExplainEndpointWorksForCandidateAudience() throws Exception {
        String candidateToken = signupCandidateWithProfile();
        String employerToken = signupEmployerWithProfile();
        Long jobId = createEmployerJob(employerToken);

        Long candidateId =
                candidateRepository.findAll().stream()
                        .filter(candidate -> candidate.getFirstName().equals("Explain"))
                        .findFirst()
                        .orElseThrow()
                        .getId();

        String body =
                """
                {
                  "candidateId": %d,
                  "jobId": %d,
                  "audience": "CANDIDATE"
                }
                """
                        .formatted(candidateId, jobId);

        mockMvc.perform(
                        post("/api/matching/explain")
                                .contentType(APPLICATION_JSON)
                                .content(body)
                                .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.audience").value("CANDIDATE"))
                .andExpect(jsonPath("$.data.disclaimer").value(MatchExplanationGenerator.DISCLAIMER));
    }

    @Test
    void employerApplicationExplanationWorksForRecruiter() throws Exception {
        String employerToken = signupEmployerWithProfile();
        Long jobId = createEmployerJob(employerToken);
        Long candidateId = signupApplicantCandidate();
        Long applicationId = seedApplication(employerToken, jobId, candidateId);

        mockMvc.perform(
                        get("/api/employer/applications/" + applicationId + "/explanation")
                                .header("Authorization", "Bearer " + employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.audience").value("RECRUITER"))
                .andExpect(jsonPath("$.data.scoreBreakdown.experience").isNumber())
                .andExpect(jsonPath("$.data.disclaimer").value(MatchExplanationGenerator.DISCLAIMER));
    }

    private Long seedApplication(String employerToken, Long jobId, Long candidateId) throws Exception {
        Long employerId =
                employerRepository.findAll().stream()
                        .findFirst()
                        .orElseThrow()
                        .getId();

        Job job = jobRepository.findById(jobId).orElseThrow();
        Candidate candidate = candidateRepository.findById(candidateId).orElseThrow();

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setEmployerId(employerId);
        application.setStage(PipelineStage.APPLIED);
        return jobApplicationRepository.save(application).getId();
    }

    private Long createEmployerJob(String employerToken) throws Exception {
        MvcResult result =
                mockMvc.perform(
                                post("/api/employers/jobs")
                                        .contentType(APPLICATION_JSON)
                                        .content(
                                                """
                                                {
                                                  "title": "Senior Java Engineer",
                                                  "location": "Remote",
                                                  "description": "Build APIs with Java and Spring.",
                                                  "skills": ["Java", "Spring"],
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

    private Long signupApplicantCandidate() throws Exception {
        String signupBody =
                """
                {
                  "email": "explain-applicant-%d@hirelens.dev",
                  "password": "password123",
                  "role": "CANDIDATE"
                }
                """
                        .formatted(System.nanoTime());

        MvcResult signupResult =
                mockMvc.perform(
                                post("/api/auth/signup")
                                        .contentType(APPLICATION_JSON)
                                        .content(signupBody))
                        .andExpect(status().isCreated())
                        .andReturn();

        String token =
                objectMapper
                        .readTree(signupResult.getResponse().getContentAsString())
                        .path("data")
                        .path("accessToken")
                        .asText();

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "firstName": "Applicant",
                                          "lastName": "One",
                                          "profileStatus": "ACTIVE",
                                          "skills": ["Java"]
                                        }
                                        """)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        JsonNode user =
                objectMapper
                        .readTree(signupResult.getResponse().getContentAsString())
                        .path("data")
                        .path("user");
        return candidateRepository
                .findByUser_Id(user.path("id").asLong())
                .map(Candidate::getId)
                .orElseThrow();
    }

    private String signupEmployerWithProfile() throws Exception {
        String signupBody =
                """
                {
                  "email": "explain-employer-%d@hirelens.dev",
                  "password": "password123",
                  "role": "EMPLOYER_ADMIN"
                }
                """
                        .formatted(System.nanoTime());

        MvcResult signupResult =
                mockMvc.perform(
                                post("/api/auth/signup")
                                        .contentType(APPLICATION_JSON)
                                        .content(signupBody))
                        .andExpect(status().isCreated())
                        .andReturn();

        String token =
                objectMapper
                        .readTree(signupResult.getResponse().getContentAsString())
                        .path("data")
                        .path("accessToken")
                        .asText();

        mockMvc.perform(
                        post("/api/employers/profile")
                                .contentType(APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "jobTitle": "Talent Lead",
                                          "company": {
                                            "name": "Explainable Hiring Co",
                                            "website": "https://explain.example.com"
                                          }
                                        }
                                        """)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        return token;
    }

    private String signupCandidateWithProfile() throws Exception {
        String signupBody =
                """
                {
                  "email": "explain-candidate-%d@hirelens.dev",
                  "password": "password123",
                  "role": "CANDIDATE"
                }
                """
                        .formatted(System.nanoTime());

        MvcResult signupResult =
                mockMvc.perform(
                                post("/api/auth/signup")
                                        .contentType(APPLICATION_JSON)
                                        .content(signupBody))
                        .andExpect(status().isCreated())
                        .andReturn();

        String accessToken =
                objectMapper
                        .readTree(signupResult.getResponse().getContentAsString())
                        .path("data")
                        .path("accessToken")
                        .asText();

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "firstName": "Explain",
                                          "lastName": "Candidate",
                                          "profileStatus": "ACTIVE",
                                          "location": "Remote",
                                          "skills": ["Java", "Spring Boot"]
                                        }
                                        """)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated());

        return accessToken;
    }
}
