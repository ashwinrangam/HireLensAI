package com.hirelens.app.candidate;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class ResumeControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void candidateCanUploadListAndDeleteResume() throws Exception {
        String accessToken = signupCandidateAndGetAccessToken();
        createCandidateProfile(accessToken);

        MockMultipartFile resumeFile =
                new MockMultipartFile(
                        "file",
                        "alex-resume.pdf",
                        "application/pdf",
                        com.hirelens.candidate.parsing.SampleResumeFiles.textBasedPdf());

        MvcResult uploadResult =
                mockMvc.perform(
                                multipart("/api/candidates/resumes/upload")
                                        .file(resumeFile)
                                        .header("Authorization", "Bearer " + accessToken))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.success").value(true))
                        .andExpect(jsonPath("$.data.fileName").value("alex-resume.pdf"))
                        .andExpect(jsonPath("$.data.parsedStatus").value("PARSED"))
                        .andExpect(jsonPath("$.data.active").value(true))
                        .andReturn();

        Long resumeId =
                objectMapper
                        .readTree(uploadResult.getResponse().getContentAsString())
                        .path("data")
                        .path("id")
                        .asLong();

        mockMvc.perform(
                        get("/api/candidates/resumes")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        mockMvc.perform(
                        get("/api/candidates/resumes/" + resumeId)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(resumeId));

        mockMvc.perform(
                        delete("/api/candidates/resumes/" + resumeId)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        get("/api/candidates/resumes/" + resumeId)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsUnsupportedResumeType() throws Exception {
        String accessToken = signupCandidateAndGetAccessToken();
        createCandidateProfile(accessToken);

        MockMultipartFile invalidFile =
                new MockMultipartFile("file", "notes.txt", "text/plain", "plain text".getBytes());

        mockMvc.perform(
                        multipart("/api/candidates/resumes/upload")
                                .file(invalidFile)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void requiresAuthentication() throws Exception {
        MockMultipartFile resumeFile =
                new MockMultipartFile("file", "resume.pdf", "application/pdf", "pdf".getBytes());

        mockMvc.perform(multipart("/api/candidates/resumes/upload").file(resumeFile))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deniesEmployerAccess() throws Exception {
        String signupBody =
                """
                {
                  "email": "employer-resume@hirelens.dev",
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

        String accessToken =
                objectMapper
                        .readTree(signupResult.getResponse().getContentAsString())
                        .path("data")
                        .path("accessToken")
                        .asText();

        MockMultipartFile resumeFile =
                new MockMultipartFile("file", "resume.pdf", "application/pdf", "pdf".getBytes());

        mockMvc.perform(
                        multipart("/api/candidates/resumes/upload")
                                .file(resumeFile)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());
    }

    private String signupCandidateAndGetAccessToken() throws Exception {
        String signupBody =
                """
                {
                  "email": "resume-candidate@hirelens.dev",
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

        JsonNode signupJson =
                objectMapper.readTree(signupResult.getResponse().getContentAsString());
        return signupJson.path("data").path("accessToken").asText();
    }

    private void createCandidateProfile(String accessToken) throws Exception {
        String profileBody =
                """
                {
                  "firstName": "Alex",
                  "lastName": "Rivera",
                  "headline": "Engineer",
                  "location": "Remote",
                  "profileStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(profileBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated());
    }
}
