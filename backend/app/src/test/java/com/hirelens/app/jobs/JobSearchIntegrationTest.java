package com.hirelens.app.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.service.JwtService;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobRepository;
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
class JobSearchIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JobRepository jobRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    @Test
    void keywordSearchReturnsMatchingActiveJobs() throws Exception {
        String adminToken = createAdminAccessToken();
        Long jobId = createManualJob(adminToken, "Senior Java Platform Engineer", "HireLens Labs");

        String candidateToken = createCandidateAccessToken();

        MvcResult result =
                mockMvc.perform(
                                get("/api/jobs/search")
                                        .param("q", "java")
                                        .param("company", "HireLens")
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isOk())
                        .andReturn();

        JsonNode data =
                objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("results").isArray()).isTrue();
        assertThat(data.path("totalElements").asLong()).isGreaterThan(0);
        assertThat(data.path("results").get(0).path("jobId").asLong()).isEqualTo(jobId);
        assertThat(data.path("results").get(0).path("title").asText()).contains("Java");
    }

    @Test
    void keywordSearchReturnsEmptyListWhenNoMatches() throws Exception {
        String candidateToken = createCandidateAccessToken();

        MvcResult result =
                mockMvc.perform(
                                get("/api/jobs/search")
                                        .param("q", "nonexistent-role-xyz")
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isOk())
                        .andReturn();

        JsonNode data =
                objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("results").isArray()).isTrue();
        assertThat(data.path("results")).isEmpty();
        assertThat(data.path("totalElements").asLong()).isZero();
    }

    @Test
    void semanticSearchAcceptsNaturalLanguageQuery() throws Exception {
        String adminToken = createAdminAccessToken();
        createManualJob(adminToken, "DevOps Engineer", "CloudOps Inc");

        String candidateToken = createCandidateAccessToken();
        String body =
                """
                {
                  "query": "devops cloud infrastructure role",
                  "page": 0,
                  "size": 10
                }
                """;

        mockMvc.perform(
                        post("/api/jobs/semantic-search")
                                .contentType(APPLICATION_JSON)
                                .content(body)
                                .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isOk());
    }

    @Test
    void getJobDetailReturnsActiveJob() throws Exception {
        String adminToken = createAdminAccessToken();
        Long jobId = createManualJob(adminToken, "Staff Backend Engineer", "Detail Corp");

        String candidateToken = createCandidateAccessToken();

        MvcResult result =
                mockMvc.perform(
                                get("/api/jobs/{jobId}", jobId)
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isOk())
                        .andReturn();

        JsonNode data =
                objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("jobId").asLong()).isEqualTo(jobId);
        assertThat(data.path("title").asText()).isEqualTo("Staff Backend Engineer");
        assertThat(data.path("company").asText()).isEqualTo("Detail Corp");
    }

    @Test
    void getJobDetailReturnsNotFoundForMissingJob() throws Exception {
        String candidateToken = createCandidateAccessToken();

        mockMvc.perform(
                        get("/api/jobs/{jobId}", 999999L)
                                .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isNotFound());
    }

    private Long createManualJob(String adminToken, String title, String companyName) throws Exception {
        String body =
                """
                {
                  "title": "%s",
                  "companyName": "%s",
                  "location": "Remote",
                  "description": "Build scalable backend services with Java and Spring.",
                  "skills": ["Java", "Spring Boot"],
                  "employmentType": "FULL_TIME",
                  "remoteStatus": "REMOTE",
                  "applyUrl": "https://example.com/jobs/%s",
                  "status": "ACTIVE",
                  "externalSourceId": "%s"
                }
                """
                        .formatted(title, companyName, title.replace(" ", "-").toLowerCase(), title.replace(" ", "-"));

        MvcResult result =
                mockMvc.perform(
                                post("/api/v1/jobs/manual")
                                        .contentType(APPLICATION_JSON)
                                        .content(body)
                                        .header("Authorization", "Bearer " + adminToken))
                        .andExpect(status().isCreated())
                        .andReturn();

        Long jobId =
                objectMapper
                        .readTree(result.getResponse().getContentAsString())
                        .path("data")
                        .path("id")
                        .asLong();
        assertThat(jobRepository.findById(jobId)).isPresent();
        assertThat(jobRepository.findById(jobId).orElseThrow().getStatus()).isEqualTo(JobStatus.ACTIVE);
        return jobId;
    }

    private String createAdminAccessToken() {
        User admin = new User();
        admin.setEmail("admin-job-search-" + System.nanoTime() + "@hirelens.dev");
        admin.setPasswordHash(passwordEncoder.encode("password123"));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        admin = userRepository.save(admin);
        return jwtService.generateAccessToken(admin);
    }

    private String createCandidateAccessToken() {
        User candidate = new User();
        candidate.setEmail("candidate-job-search-" + System.nanoTime() + "@hirelens.dev");
        candidate.setPasswordHash(passwordEncoder.encode("password123"));
        candidate.setRole(Role.CANDIDATE);
        candidate.setEnabled(true);
        candidate = userRepository.save(candidate);
        return jwtService.generateAccessToken(candidate);
    }
}
