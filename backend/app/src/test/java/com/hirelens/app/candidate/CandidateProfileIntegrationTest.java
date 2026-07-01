package com.hirelens.app.candidate;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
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
class CandidateProfileIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void candidateProfileCrudFlowWorks() throws Exception {
        String accessToken = signupCandidateAndGetAccessToken();

        String createBody =
                """
                {
                  "firstName": "Alex",
                  "lastName": "Rivera",
                  "headline": "Backend Engineer",
                  "location": "Remote",
                  "skills": ["Java", "Spring Boot"],
                  "experienceSummary": "5 years building APIs",
                  "profileStatus": "ACTIVE",
                  "contactEmail": "alex.contact@example.com",
                  "phone": "+1-555-0100"
                }
                """;

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(createBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.firstName").value("Alex"))
                .andExpect(jsonPath("$.data.audit.createdAt").isNotEmpty());

        mockMvc.perform(
                        get("/api/candidates/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("profile-candidate@hirelens.dev"));

        String updateBody =
                """
                {
                  "firstName": "Alexandra",
                  "lastName": "Rivera",
                  "headline": "Senior Backend Engineer",
                  "location": "Austin",
                  "skills": ["Java", "Kafka"],
                  "experienceSummary": "7 years building APIs",
                  "profileStatus": "ACTIVE",
                  "contactEmail": "alexandra.contact@example.com",
                  "phone": "+1-555-0101"
                }
                """;

        mockMvc.perform(
                        put("/api/candidates/profile/me")
                                .contentType(APPLICATION_JSON)
                                .content(updateBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Alexandra"))
                .andExpect(jsonPath("$.data.audit.updatedAt").isNotEmpty());

        mockMvc.perform(
                        delete("/api/candidates/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        get("/api/candidates/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidContactEmail() throws Exception {
        String accessToken = signupCandidateAndGetAccessToken();

        String invalidBody =
                """
                {
                  "firstName": "Alex",
                  "lastName": "Rivera",
                  "contactEmail": "not-an-email"
                }
                """;

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(invalidBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(
                        jsonPath("$.message")
                                .value(
                                        "contactEmail: Contact email must be a valid email address"));
    }

    @Test
    void rejectsInvalidProfileStatusEnum() throws Exception {
        String accessToken = signupCandidateAndGetAccessToken();

        String invalidBody =
                """
                {
                  "firstName": "Alex",
                  "lastName": "Rivera",
                  "profileStatus": "NOT_A_STATUS"
                }
                """;

        mockMvc.perform(
                        post("/api/candidates/profile")
                                .contentType(APPLICATION_JSON)
                                .content(invalidBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void deniesEmployerAccess() throws Exception {
        String signupBody =
                """
                {
                  "email": "employer-profile@hirelens.dev",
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

        mockMvc.perform(
                        get("/api/candidates/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());
    }

    private String signupCandidateAndGetAccessToken() throws Exception {
        String signupBody =
                """
                {
                  "email": "profile-candidate@hirelens.dev",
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

        return objectMapper
                .readTree(signupResult.getResponse().getContentAsString())
                .path("data")
                .path("accessToken")
                .asText();
    }
}
