package com.hirelens.app.auth;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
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
class AuthControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void signupLoginAndRefreshFlowWorks() throws Exception {
        String signupBody =
                """
                {
                  "email": "candidate@hirelens.dev",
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
                        .andExpect(jsonPath("$.success").value(true))
                        .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                        .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                        .andReturn();

        JsonNode signupJson =
                objectMapper.readTree(signupResult.getResponse().getContentAsString());
        String refreshToken = signupJson.path("data").path("refreshToken").asText();

        String loginBody =
                """
                {
                  "email": "candidate@hirelens.dev",
                  "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("CANDIDATE"));

        String refreshBody =
                """
                {
                  "refreshToken": "%s"
                }
                """
                        .formatted(refreshToken);

        mockMvc.perform(
                        post("/api/auth/refresh-token")
                                .contentType(APPLICATION_JSON)
                                .content(refreshBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    void protectedEndpointRequiresJwt() throws Exception {
        mockMvc.perform(get("/api/v1/jobs/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void roleBasedAccessDeniesCandidateOnEmployerRoute() throws Exception {
        String signupBody =
                """
                {
                  "email": "employer-user@hirelens.dev",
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

        mockMvc.perform(get("/api/v1/candidate/1").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidRefreshTokenIsRejected() throws Exception {
        String refreshBody =
                """
                {
                  "refreshToken": "invalid-token"
                }
                """;

        mockMvc.perform(
                        post("/api/auth/refresh-token")
                                .contentType(APPLICATION_JSON)
                                .content(refreshBody))
                .andExpect(status().isUnauthorized());
    }
}
