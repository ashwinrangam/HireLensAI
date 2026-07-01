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
import com.hirelens.candidate.repository.ResumeRepository;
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
class ResumeEnrichmentPipelineIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private ResumeEnrichmentRepository enrichmentRepository;

    @Test
    void parsedResumeTriggersStructuredEnrichment() throws Exception {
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
        assertThat(enrichment.getSkills()).isNotEmpty();
        assertThat(enrichment.getSeniority()).isNotNull();
    }

    private String signupAndCreateProfile() throws Exception {
        String signupBody =
                """
                {
                  "email": "enrichment-candidate@hirelens.dev",
                  "password": "password123",
                  "role": "CANDIDATE"
                }
                """;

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
                  "firstName": "Alex",
                  "lastName": "Rivera",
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
