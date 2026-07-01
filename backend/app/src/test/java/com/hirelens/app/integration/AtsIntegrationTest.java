package com.hirelens.app.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class AtsIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void employerCanConnectListAndDisconnectMockAts() throws Exception {
        String accessToken = signupEmployerAndGetAccessToken();
        createEmployerProfile(accessToken);

        String connectBody =
                """
                {
                  "provider": "MOCK",
                  "displayName": "Dev Mock ATS",
                  "credentials": {
                    "apiKey": "mock-test-key"
                  }
                }
                """;

        MvcResult connectResult =
                mockMvc.perform(
                                post("/api/integrations/ats/connect")
                                        .contentType(APPLICATION_JSON)
                                        .content(connectBody)
                                        .header("Authorization", "Bearer " + accessToken))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.data.provider").value("MOCK"))
                        .andExpect(jsonPath("$.data.status").value("CONNECTED"))
                        .andExpect(jsonPath("$.data.displayName").value("Dev Mock ATS"))
                        .andReturn();

        Long connectionId =
                objectMapper
                        .readTree(connectResult.getResponse().getContentAsString())
                        .path("data")
                        .path("id")
                        .asLong();

        mockMvc.perform(
                        get("/api/integrations/ats")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].provider").value("MOCK"))
                .andExpect(jsonPath("$.data[0].credentials").doesNotExist());

        mockMvc.perform(
                        delete("/api/integrations/ats/" + connectionId)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        get("/api/integrations/ats")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DISCONNECTED"));
    }

    @Test
    void deniesCandidateAccessToAtsEndpoints() throws Exception {
        String accessToken = signupCandidateAndGetAccessToken();

        mockMvc.perform(
                        get("/api/integrations/ats")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());
    }

    private String signupEmployerAndGetAccessToken() throws Exception {
        return signupAndGetAccessToken("ats-employer@hirelens.dev", "EMPLOYER_ADMIN");
    }

    private String signupCandidateAndGetAccessToken() throws Exception {
        return signupAndGetAccessToken("ats-candidate@hirelens.dev", "CANDIDATE");
    }

    private String signupAndGetAccessToken(String email, String role) throws Exception {
        String signupBody =
                """
                {
                  "email": "%s",
                  "password": "password123",
                  "role": "%s"
                }
                """
                        .formatted(email, role);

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

    private void createEmployerProfile(String accessToken) throws Exception {
        String profileBody =
                """
                {
                  "jobTitle": "Head of Talent",
                  "company": {
                    "name": "ATS Test Co"
                  }
                }
                """;

        mockMvc.perform(
                        post("/api/employers/profile")
                                .contentType(APPLICATION_JSON)
                                .content(profileBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated());
    }
}
