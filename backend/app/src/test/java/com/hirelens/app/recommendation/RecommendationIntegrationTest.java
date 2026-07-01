package com.hirelens.app.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.candidate.parsing.SampleResumeFiles;
import com.hirelens.search.repository.CandidateEmbeddingRepository;
import com.hirelens.search.repository.JobEmbeddingRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RecommendationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CandidateEmbeddingRepository candidateEmbeddingRepository;
    @Autowired private JobEmbeddingRepository jobEmbeddingRepository;

    @Test
    void candidateReceivesRankedJobRecommendationsWithScores() throws Exception {
        String employerToken = signupEmployerAndCreateProfile();
        Long jobId = createEmployerJob(employerToken);
        assertThat(jobEmbeddingRepository.findByJobId(jobId)).isPresent();

        String candidateToken = signupAndCreateProfile();
        uploadResume(candidateToken);

        MvcResult result =
                mockMvc.perform(
                                get("/api/recommendations/jobs")
                                        .param("page", "0")
                                        .param("size", "10")
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isOk())
                        .andReturn();

        JsonNode data =
                objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("content").isArray()).isTrue();
        assertThat(data.path("content")).isNotEmpty();
        assertThat(data.path("totalElements").asInt()).isPositive();

        JsonNode first = data.path("content").get(0);
        assertThat(findJobIds(data.path("content"))).contains(jobId);
        assertThat(first.path("matchScore").asInt()).isBetween(0, 100);
        assertThat(first.path("explanationSummary").asText()).isNotBlank();
        assertThat(first.path("title").asText()).isNotBlank();
    }

    private List<Long> findJobIds(JsonNode content) {
        List<Long> jobIds = new ArrayList<>();
        for (JsonNode item : content) {
            jobIds.add(item.path("jobId").asLong());
        }
        return jobIds;
    }

    @Test
    void employerReceivesRankedCandidateRecommendationsForOwnedJob() throws Exception {
        seedCandidateWithSkills("Rec", "Candidate", "Java,Kubernetes");

        String employerToken = signupEmployerAndCreateProfile();
        Long employerJobId = createEmployerJob(employerToken);

        MvcResult result =
                mockMvc.perform(
                                get("/api/recommendations/jobs/" + employerJobId + "/candidates")
                                        .param("page", "0")
                                        .param("size", "10")
                                        .header("Authorization", "Bearer " + employerToken))
                        .andExpect(status().isOk())
                        .andReturn();

        JsonNode data =
                objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("content").isArray()).isTrue();
        if (data.path("content").size() > 0) {
            JsonNode first = data.path("content").get(0);
            assertThat(first.path("fitScore").asInt()).isBetween(0, 100);
            assertThat(first.path("explanationSummary").asText()).isNotBlank();
            assertThat(first.path("candidateId").asLong()).isPositive();
        }
    }

    private void seedCandidateWithSkills(String firstName, String lastName, String skillsCsv)
            throws Exception {
        String token = signupCandidateWithName(firstName, lastName);
        String profileBody =
                """
                {
                  "firstName": "%s",
                  "lastName": "%s",
                  "headline": "Platform Engineer",
                  "location": "Remote",
                  "skills": [%s],
                  "experienceSummary": "Built Java platform services.",
                  "profileStatus": "ACTIVE"
                }
                """
                        .formatted(
                                firstName,
                                lastName,
                                skillsCsv.contains(",")
                                        ? "\""
                                                + skillsCsv.replace(",", "\",\"")
                                                + "\""
                                        : "\"" + skillsCsv + "\"");

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(profileBody)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());
    }

    private String signupCandidateWithName(String firstName, String lastName) throws Exception {
        String signupBody =
                """
                {
                  "email": "%s-%s-%d@hirelens.dev",
                  "password": "password123",
                  "role": "CANDIDATE"
                }
                """
                        .formatted(
                                firstName.toLowerCase(),
                                lastName.toLowerCase(),
                                System.nanoTime());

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

    private String signupEmployerAndCreateProfile() throws Exception {
        String signupBody =
                """
                {
                  "email": "rec-employer-%d@hirelens.dev",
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

        String accessToken =
                objectMapper
                        .readTree(signupResult.getResponse().getContentAsString())
                        .path("data")
                        .path("accessToken")
                        .asText();

        String profileBody =
                """
                {
                  "jobTitle": "Lead Recruiter",
                  "company": {
                    "name": "Rec Labs",
                    "website": "https://reclabs.example"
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

    private Long createEmployerJob(String employerToken) throws Exception {
        String body =
                """
                {
                  "title": "Senior Platform Engineer",
                  "location": "Remote",
                  "description": "Build reliable platform services with Java and Kubernetes.",
                  "skills": ["Java", "Kubernetes"],
                  "employmentType": "FULL_TIME",
                  "remoteStatus": "REMOTE",
                  "status": "ACTIVE"
                }
                """;

        MvcResult result =
                mockMvc.perform(
                                post("/api/employer/jobs")
                                        .contentType(APPLICATION_JSON)
                                        .content(body)
                                        .header("Authorization", "Bearer " + employerToken))
                        .andExpect(status().isCreated())
                        .andReturn();

        return objectMapper
                .readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("id")
                .asLong();
    }

    private void uploadResume(String accessToken) throws Exception {
        MockMultipartFile resumeFile =
                new MockMultipartFile(
                        "file",
                        "rec-candidate.pdf",
                        "application/pdf",
                        SampleResumeFiles.textBasedPdf());

        mockMvc.perform(
                        multipart("/api/candidates/resumes/upload")
                                .file(resumeFile)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated());
    }

    private String signupAndCreateProfile() throws Exception {
        String signupBody =
                """
                {
                  "email": "rec-candidate-%d@hirelens.dev",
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

        String profileBody =
                """
                {
                  "firstName": "Rec",
                  "lastName": "Candidate",
                  "profileStatus": "ACTIVE",
                  "skills": ["Java", "Kubernetes"]
                }
                """;

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(profileBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated());

        return accessToken;
    }
}
