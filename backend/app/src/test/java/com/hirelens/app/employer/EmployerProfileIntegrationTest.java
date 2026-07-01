package com.hirelens.app.employer;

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
class EmployerProfileIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void employerProfileCrudFlowWorks() throws Exception {
        String accessToken = signupEmployerAndGetAccessToken();

        String createBody =
                """
                {
                  "jobTitle": "Head of Talent",
                  "department": "HR",
                  "phone": "+1-555-0300",
                  "company": {
                    "name": "HireLens Labs",
                    "website": "https://hirelens.dev",
                    "industry": "Technology",
                    "companySize": "MEDIUM",
                    "location": "San Francisco",
                    "description": "AI hiring platform",
                    "logoUrl": "https://hirelens.dev/logo.png",
                    "contactEmail": "hello@hirelens.dev",
                    "phone": "+1-555-0400"
                  }
                }
                """;

        mockMvc.perform(
                        post("/api/employers/profile")
                                .contentType(APPLICATION_JSON)
                                .content(createBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.company.name").value("HireLens Labs"))
                .andExpect(jsonPath("$.data.audit.createdAt").isNotEmpty());

        mockMvc.perform(
                        get("/api/employers/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("profile-employer@hirelens.dev"));

        String updateBody =
                """
                {
                  "jobTitle": "VP Talent",
                  "department": "People",
                  "phone": "+1-555-0301",
                  "accountStatus": "ACTIVE",
                  "company": {
                    "name": "HireLens Labs",
                    "website": "https://hirelens.dev/about",
                    "industry": "Technology",
                    "companySize": "LARGE",
                    "location": "Remote",
                    "description": "Updated description",
                    "logoUrl": "https://hirelens.dev/logo.png",
                    "contactEmail": "people@hirelens.dev",
                    "phone": "+1-555-0401"
                  }
                }
                """;

        mockMvc.perform(
                        put("/api/employers/profile/me")
                                .contentType(APPLICATION_JSON)
                                .content(updateBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.jobTitle").value("VP Talent"))
                .andExpect(jsonPath("$.data.company.companySize").value("LARGE"));

        mockMvc.perform(
                        delete("/api/employers/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        get("/api/employers/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidCompanyWebsite() throws Exception {
        String accessToken = signupEmployerAndGetAccessToken();

        String invalidBody =
                """
                {
                  "jobTitle": "Recruiter",
                  "company": {
                    "name": "Acme",
                    "website": "not-a-url"
                  }
                }
                """;

        mockMvc.perform(
                        post("/api/employers/profile")
                                .contentType(APPLICATION_JSON)
                                .content(invalidBody)
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(
                        jsonPath("$.message")
                                .value("company.website: Website must be a valid URL"));
    }

    @Test
    void deniesCandidateAccess() throws Exception {
        String signupBody =
                """
                {
                  "email": "candidate-on-employer@hirelens.dev",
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

        mockMvc.perform(
                        get("/api/employers/profile/me")
                                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());
    }

    private String signupEmployerAndGetAccessToken() throws Exception {
        String signupBody =
                """
                {
                  "email": "profile-employer@hirelens.dev",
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

        return objectMapper
                .readTree(signupResult.getResponse().getContentAsString())
                .path("data")
                .path("accessToken")
                .asText();
    }
}
