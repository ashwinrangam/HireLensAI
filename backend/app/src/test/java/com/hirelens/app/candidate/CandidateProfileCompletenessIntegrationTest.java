package com.hirelens.app.candidate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class CandidateProfileCompletenessIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void completenessEndpointReturnsBreakdownAndMissingSections() throws Exception {
        String accessToken = signupCandidate();

        MvcResult result =
                mockMvc.perform(
                                get("/api/candidates/profile/completeness")
                                        .header("Authorization", "Bearer " + accessToken))
                        .andExpect(status().isOk())
                        .andReturn();

        var data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("totalPercentage").asInt()).isZero();
        assertThat(data.path("missingSections").isArray()).isTrue();
        assertThat(data.path("missingSections")).isNotEmpty();
        assertThat(data.path("sections").isArray()).isTrue();
        assertThat(data.path("sections")).hasSize(7);
    }

    @Test
    void completenessScoreUpdatesWhenProfileDataChanges() throws Exception {
        String accessToken = signupCandidate();

        String updateBody =
                """
                {
                  "firstName": "Alex",
                  "lastName": "Rivera",
                  "headline": "Senior Backend Engineer",
                  "location": "Remote",
                  "phone": "+1-555-0100",
                  "skills": ["Java", "Spring Boot"],
                  "experienceSummary": "Built payment APIs and led platform projects.",
                  "profileStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(
                        put("/api/candidates/profile/me")
                                .contentType(APPLICATION_JSON)
                                .content(updateBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        MvcResult result =
                mockMvc.perform(
                                get("/api/candidates/profile/completeness")
                                        .header("Authorization", "Bearer " + accessToken))
                        .andExpect(status().isOk())
                        .andReturn();

        var data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("totalPercentage").asInt()).isEqualTo(55);
        assertThat(data.path("missingSections").toString()).doesNotContain("Profile basics");
        assertThat(data.path("missingSections").toString()).doesNotContain("Skills added");
        assertThat(data.path("missingSections").toString()).doesNotContain("Experience added");
        assertThat(data.path("missingSections").toString()).contains("Resume uploaded");
    }

    private String signupCandidate() throws Exception {
        String signupBody =
                """
                {
                  "email": "completeness-%d@hirelens.dev",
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
