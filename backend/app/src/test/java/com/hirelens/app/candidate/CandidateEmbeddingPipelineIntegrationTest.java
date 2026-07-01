package com.hirelens.app.candidate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.repository.ResumeEnrichmentRepository;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.parsing.SampleResumeFiles;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.search.embedding.CandidateEmbeddingPipelineService;
import com.hirelens.search.entity.EmbeddingIndexStatus;
import com.hirelens.search.queue.CandidateEmbeddingJobMessage;
import com.hirelens.search.repository.CandidateEmbeddingRepository;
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
class CandidateEmbeddingPipelineIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private ResumeEnrichmentRepository enrichmentRepository;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private CandidateEmbeddingRepository embeddingRepository;
    @Autowired private CandidateEmbeddingPipelineService embeddingPipelineService;

    @Test
    void enrichmentCompletedFlowGeneratesAndIndexesCandidateEmbedding() throws Exception {
        String accessToken = signupAndCreateProfile();

        MockMultipartFile resumeFile =
                new MockMultipartFile(
                        "file", "alex.pdf", "application/pdf", SampleResumeFiles.textBasedPdf());

        MvcResult uploadResult =
                mockMvc.perform(
                                multipart("/api/candidates/resumes/upload")
                                        .file(resumeFile)
                                        .header("Authorization", "Bearer " + accessToken))
                        .andExpect(status().isCreated())
                        .andReturn();

        Long resumeId =
                objectMapper
                        .readTree(uploadResult.getResponse().getContentAsString())
                        .path("data")
                        .path("id")
                        .asLong();

        var resume = resumeRepository.findById(resumeId).orElseThrow();
        assertThat(resume.getParsedStatus()).isEqualTo(ResumeParsedStatus.PARSED);

        var enrichment = enrichmentRepository.findByResumeId(resumeId).orElseThrow();
        assertThat(enrichment.getStatus()).isEqualTo(EnrichmentStatus.COMPLETED);

        Long candidateId = resume.getCandidate().getId();
        var embedding = embeddingRepository.findByCandidateId(candidateId).orElseThrow();

        assertThat(embedding.getCandidateId()).isEqualTo(candidateId);
        assertThat(embedding.getResumeId()).isEqualTo(resumeId);
        assertThat(embedding.getEnrichmentId()).isEqualTo(enrichment.getId());
        assertThat(embedding.getModelName()).isEqualTo("hirelens-hash-embedding-v1");
        assertThat(embedding.getVectorVersion()).isEqualTo("1");
        assertThat(embedding.getSourceHash()).isNotBlank();
        assertThat(embedding.getDimensions()).isEqualTo(384);
        assertThat(embedding.getEmbeddingVector()).isNotBlank();
        assertThat(embedding.getGeneratedAt()).isNotNull();
        assertThat(embedding.getIndexStatus()).isEqualTo(EmbeddingIndexStatus.INDEXED);
    }

    @Test
    void skipsRegenerationWhenSourceProfileHasNotChanged() throws Exception {
        String accessToken = signupAndCreateProfile();

        MockMultipartFile resumeFile =
                new MockMultipartFile(
                        "file", "sam.pdf", "application/pdf", SampleResumeFiles.textBasedPdf());

        MvcResult uploadResult =
                mockMvc.perform(
                                multipart("/api/candidates/resumes/upload")
                                        .file(resumeFile)
                                        .header("Authorization", "Bearer " + accessToken))
                        .andExpect(status().isCreated())
                        .andReturn();

        Long resumeId =
                objectMapper
                        .readTree(uploadResult.getResponse().getContentAsString())
                        .path("data")
                        .path("id")
                        .asLong();

        var resume = resumeRepository.findById(resumeId).orElseThrow();
        Long candidateId = resume.getCandidate().getId();
        var enrichment = enrichmentRepository.findByResumeId(resumeId).orElseThrow();

        var firstEmbedding = embeddingRepository.findByCandidateId(candidateId).orElseThrow();
        String originalVector = firstEmbedding.getEmbeddingVector();
        String originalHash = firstEmbedding.getSourceHash();

        embeddingPipelineService.processEmbeddingJob(
                new CandidateEmbeddingJobMessage(candidateId, resumeId, enrichment.getId()));

        var secondPass = embeddingRepository.findByCandidateId(candidateId).orElseThrow();
        assertThat(secondPass.getIndexStatus()).isEqualTo(EmbeddingIndexStatus.SKIPPED);
        assertThat(secondPass.getSourceHash()).isEqualTo(originalHash);
        assertThat(secondPass.getEmbeddingVector()).isEqualTo(originalVector);
    }

    private String signupAndCreateProfile() throws Exception {
        String signupBody =
                """
                {
                  "email": "embedding-candidate-%d@hirelens.dev",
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
                  "firstName": "Sam",
                  "lastName": "Lee",
                  "profileStatus": "ACTIVE"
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
