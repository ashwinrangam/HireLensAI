package com.hirelens.app.candidate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.candidate.parsing.SampleResumeFiles;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.jobs.ingestion.CreateManualJobCommand;
import com.hirelens.jobs.ingestion.JobIngestionPipelineService;
import com.hirelens.jobs.ingestion.JobNormalizationMapper;
import com.hirelens.search.repository.CandidateEmbeddingRepository;
import com.hirelens.search.repository.JobEmbeddingRepository;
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
class CandidateJobMatchIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private CandidateEmbeddingRepository candidateEmbeddingRepository;
    @Autowired private JobEmbeddingRepository jobEmbeddingRepository;
    @Autowired private JobIngestionPipelineService jobIngestionPipelineService;
    @Autowired private JobNormalizationMapper jobNormalizationMapper;

    @Test
    void candidateWithEmbeddingReceivesScoredJobMatches() throws Exception {
        String candidateToken = signupAndCreateProfile();
        uploadResume(candidateToken);

        Long jobId = createActiveJob();
        assertThat(jobEmbeddingRepository.findByJobId(jobId)).isPresent();

        MvcResult matchesResult =
                mockMvc.perform(
                                get("/api/candidates/jobs/matches")
                                        .param("limit", "5")
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isOk())
                        .andReturn();

        JsonNode data =
                objectMapper
                        .readTree(matchesResult.getResponse().getContentAsString())
                        .path("data");
        assertThat(data.path("embeddingAvailable").asBoolean()).isTrue();
        assertThat(data.path("matches").isArray()).isTrue();
        assertThat(data.path("matches")).isNotEmpty();

        JsonNode firstMatch = data.path("matches").get(0);
        assertThat(firstMatch.path("job").path("id").asLong()).isEqualTo(jobId);
        assertThat(firstMatch.path("match").path("overallScore").asInt()).isBetween(0, 100);
        assertThat(firstMatch.path("match").path("skillMatch").asText()).isEqualTo("pending");
    }

    @Test
    void similarityEndpointComparesCandidateWithSelectedJobs() throws Exception {
        String candidateToken = signupAndCreateProfile();
        uploadResume(candidateToken);

        Long jobId = createActiveJob();

        Long candidateId =
                candidateRepository.findAll().stream()
                        .filter(candidate -> candidate.getFirstName().equals("Match"))
                        .findFirst()
                        .orElseThrow()
                        .getId();
        assertThat(candidateEmbeddingRepository.findByCandidateId(candidateId)).isPresent();

        String body =
                """
                {
                  "jobIds": [%d]
                }
                """
                        .formatted(jobId);

        MvcResult result =
                mockMvc.perform(
                                post("/api/jobs/similarity")
                                        .contentType(APPLICATION_JSON)
                                        .content(body)
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isOk())
                        .andReturn();

        JsonNode matches =
                objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("matches");
        assertThat(matches.isArray()).isTrue();
        assertThat(matches).hasSize(1);
        assertThat(matches.get(0).path("match").path("overallScore").asInt()).isBetween(0, 100);
    }

    @Test
    void missingEmbeddingReturnsFallbackGuidance() throws Exception {
        String candidateToken = signupAndCreateProfile();

        MvcResult result =
                mockMvc.perform(
                                get("/api/candidates/jobs/matches")
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isUnprocessableEntity())
                        .andReturn();

        JsonNode data =
                objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("embeddingAvailable").asBoolean()).isFalse();
        assertThat(data.path("message").asText()).contains("profile");
    }

    private void uploadResume(String accessToken) throws Exception {
        MockMultipartFile resumeFile =
                new MockMultipartFile(
                        "file",
                        "match-candidate.pdf",
                        "application/pdf",
                        SampleResumeFiles.textBasedPdf());

        mockMvc.perform(
                        multipart("/api/candidates/resumes/upload")
                                .file(resumeFile)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated());
    }

    private Long createActiveJob() {
        long suffix = System.nanoTime();
        var job =
                jobIngestionPipelineService.persistJob(
                        jobNormalizationMapper.toManualRecord(
                                new CreateManualJobCommand(
                                        "Senior Platform Engineer",
                                        "HireLens Labs",
                                        "Remote",
                                        "Build reliable platform services with Java and Kubernetes.",
                                        null,
                                        null,
                                        null,
                                        List.of("Java", "Kubernetes"),
                                        EmploymentType.FULL_TIME,
                                        RemoteStatus.REMOTE,
                                        "https://example.com/jobs/match-platform-" + suffix,
                                        JobStatus.ACTIVE,
                                        "match-platform-" + suffix)));
        return job.getId();
    }

    private String signupAndCreateProfile() throws Exception {
        String signupBody =
                """
                {
                  "email": "match-candidate-%d@hirelens.dev",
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
                  "firstName": "Match",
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
