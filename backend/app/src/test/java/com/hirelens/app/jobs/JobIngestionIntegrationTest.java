package com.hirelens.app.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.service.JwtService;
import com.hirelens.jobs.entity.JobSourceType;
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
class JobIngestionIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JobRepository jobRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    @Test
    void adzunaIngestionCreatesJobsAndSkipsDuplicatesOnSecondRun() throws Exception {
        String adminToken = createAdminAccessToken();

        MvcResult firstRun =
                mockMvc.perform(
                                post("/api/v1/jobs/ingestion/adzuna")
                                        .header("Authorization", "Bearer " + adminToken))
                        .andExpect(status().isOk())
                        .andReturn();

        var firstData =
                objectMapper.readTree(firstRun.getResponse().getContentAsString()).path("data");
        assertThat(firstData.path("createdCount").asInt()).isGreaterThan(0);
        assertThat(jobRepository.findAll()).isNotEmpty();

        MvcResult secondRun =
                mockMvc.perform(
                                post("/api/v1/jobs/ingestion/adzuna")
                                        .header("Authorization", "Bearer " + adminToken))
                        .andExpect(status().isOk())
                        .andReturn();

        var secondData =
                objectMapper.readTree(secondRun.getResponse().getContentAsString()).path("data");
        assertThat(secondData.path("createdCount").asInt()).isZero();
        assertThat(secondData.path("skippedCount").asInt() + secondData.path("updatedCount").asInt())
                .isGreaterThan(0);
    }

    @Test
    void manualJobCreationUsesUnifiedSchema() throws Exception {
        String adminToken = createAdminAccessToken();

        String body =
                """
                {
                  "title": "Staff Platform Engineer",
                  "companyName": "HireLens Labs",
                  "location": "Remote",
                  "description": "Own platform reliability and developer tooling.",
                  "skills": ["Kubernetes", "Java"],
                  "employmentType": "FULL_TIME",
                  "remoteStatus": "REMOTE",
                  "applyUrl": "https://example.com/jobs/manual-staff-platform",
                  "status": "ACTIVE",
                  "externalSourceId": "manual-staff-platform"
                }
                """;

        MvcResult result =
                mockMvc.perform(
                                post("/api/v1/jobs/manual")
                                        .contentType(APPLICATION_JSON)
                                        .content(body)
                                        .header("Authorization", "Bearer " + adminToken))
                        .andExpect(status().isCreated())
                        .andReturn();

        var data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("sourceType").asText()).isEqualTo(JobSourceType.MANUAL.name());
        assertThat(data.path("title").asText()).isEqualTo("Staff Platform Engineer");
        assertThat(data.path("companyName").asText()).isEqualTo("HireLens Labs");
    }

    private String createAdminAccessToken() {
        User admin = new User();
        admin.setEmail("admin-jobs-" + System.nanoTime() + "@hirelens.dev");
        admin.setPasswordHash(passwordEncoder.encode("password123"));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        admin = userRepository.save(admin);
        return jwtService.generateAccessToken(admin);
    }
}
