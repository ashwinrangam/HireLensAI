package com.hirelens.app.matching;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.auth.service.JwtService;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.employer.entity.Company;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.repository.CompanyRepository;
import com.hirelens.employer.repository.EmployerRepository;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.jobs.repository.JobRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MatchingEngineIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private EmployerRepository employerRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private JobRepository jobRepository;

    @Test
    void candidateJobRankingReturnsSortedMatchesWithBreakdown() throws Exception {
        String candidateToken = signupCandidateWithSkills("Java", "Spring", "Kubernetes");
        seedActiveJob("Backend Engineer", List.of("Java", "Spring"), RemoteStatus.REMOTE, 70);
        seedActiveJob("Data Analyst", List.of("SQL", "Python"), RemoteStatus.ONSITE, 30);

        MvcResult result =
                mockMvc.perform(
                                get("/api/matching/candidate/jobs")
                                        .header("Authorization", "Bearer " + candidateToken))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.data.recommendations.content").isArray())
                        .andReturn();

        JsonNode content =
                objectMapper
                        .readTree(result.getResponse().getContentAsString())
                        .path("data")
                        .path("recommendations")
                        .path("content");

        assertThat(content.size()).isGreaterThanOrEqualTo(2);
        int firstScore = content.get(0).path("totalScore").asInt();
        int secondScore = content.get(1).path("totalScore").asInt();
        assertThat(firstScore).isGreaterThanOrEqualTo(secondScore);
        assertThat(content.get(0).path("breakdown").path("skills").asInt()).isGreaterThanOrEqualTo(0);
        assertThat(content.get(0).path("explanations").path("positives").isArray()).isTrue();
    }

    @Test
    void employerCandidateRankingRequiresJobOwnership() throws Exception {
        EmployerSetup employer = seedEmployer();
        Long ownedJobId = seedEmployerJob(employer, "Senior Java Engineer", List.of("Java"));
        seedCandidateWithSkills("Alex", "Match", List.of("Java", "Spring"));

        mockMvc.perform(
                        get("/api/matching/jobs/" + ownedJobId + "/candidates")
                                .header("Authorization", "Bearer " + employer.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recommendations.content").isArray())
                .andExpect(jsonPath("$.data.recommendations.content[0].totalScore").isNumber());

        Long foreignJobId = seedEmployerJob(seedEmployer(), "Other Job", List.of("Go"));
        mockMvc.perform(
                        get("/api/matching/jobs/" + foreignJobId + "/candidates")
                                .header("Authorization", "Bearer " + employer.token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void scorePairEndpointReturnsNormalizedScore() throws Exception {
        EmployerSetup employer = seedEmployer();
        Long jobId = seedEmployerJob(employer, "Platform Engineer", List.of("Java", "AWS"));
        Long candidateId = seedCandidateWithSkills("Sam", "Dev", List.of("Java", "AWS"));

        String body =
                """
                {"candidateId": %d, "jobId": %d}
                """
                        .formatted(candidateId, jobId);

        mockMvc.perform(
                        post("/api/matching/score")
                                .contentType(APPLICATION_JSON)
                                .content(body)
                                .header("Authorization", "Bearer " + employer.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalScore").isNumber())
                .andExpect(jsonPath("$.data.breakdown.skills").isNumber())
                .andExpect(jsonPath("$.data.explanations.positives").isArray());
    }

    private String signupCandidateWithSkills(String... skills) throws Exception {
        User user = new User();
        user.setEmail("matching-candidate-" + System.nanoTime() + "@hirelens.dev");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(Role.CANDIDATE);
        user.setEnabled(true);
        user = userRepository.save(user);

        Candidate candidate = new Candidate();
        candidate.setUser(user);
        candidate.setFirstName("Taylor");
        candidate.setLastName("Candidate");
        candidate.setLocation("Remote");
        candidate.setSkills(List.of(skills));
        candidate.setActive(true);
        candidateRepository.save(candidate);

        return jwtService.generateAccessToken(user);
    }

    private Long seedCandidateWithSkills(String firstName, String lastName, List<String> skills) {
        User user = new User();
        user.setEmail(firstName.toLowerCase() + "-" + System.nanoTime() + "@hirelens.dev");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(Role.CANDIDATE);
        user.setEnabled(true);
        user = userRepository.save(user);

        Candidate candidate = new Candidate();
        candidate.setUser(user);
        candidate.setFirstName(firstName);
        candidate.setLastName(lastName);
        candidate.setLocation("Remote");
        candidate.setSkills(skills);
        candidate.setActive(true);
        return candidateRepository.save(candidate).getId();
    }

    private void seedActiveJob(String title, List<String> skills, RemoteStatus remote, int salaryMin) {
        Company company = new Company();
        company.setName("Ingested Co " + System.nanoTime());
        company = companyRepository.save(company);

        Job job = new Job();
        job.setCompany(company);
        job.setCompanyName(company.getName());
        job.setTitle(title);
        job.setDescription(title + " role");
        job.setLocation(remote == RemoteStatus.REMOTE ? "Remote" : "Austin, TX");
        job.setRemoteStatus(remote);
        job.setEmploymentType(EmploymentType.FULL_TIME);
        job.setSourceType(JobSourceType.MANUAL);
        job.setStatus(JobStatus.ACTIVE);
        job.setSkills(skills);
        job.setSalaryMin(java.math.BigDecimal.valueOf(salaryMin * 1000L));
        job.setSalaryMax(java.math.BigDecimal.valueOf((salaryMin + 40) * 1000L));
        jobRepository.save(job);
    }

    private EmployerSetup seedEmployer() {
        User user = new User();
        user.setEmail("matching-employer-" + System.nanoTime() + "@hirelens.dev");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(Role.EMPLOYER_ADMIN);
        user.setEnabled(true);
        user = userRepository.save(user);

        Company company = new Company();
        company.setName("Matching Employer Co");
        company = companyRepository.save(company);

        Employer employer = new Employer();
        employer.setUser(user);
        employer.setCompany(company);
        employer.setJobTitle("Recruiter");
        employer.setActive(true);
        employer = employerRepository.save(employer);

        return new EmployerSetup(employer, jwtService.generateAccessToken(user));
    }

    private Long seedEmployerJob(EmployerSetup employer, String title, List<String> skills) {
        Job job = new Job();
        job.setCompany(employer.employer().getCompany());
        job.setCompanyName(employer.employer().getCompany().getName());
        job.setEmployerId(employer.employer().getId());
        job.setTitle(title);
        job.setDescription(title);
        job.setLocation("Remote");
        job.setRemoteStatus(RemoteStatus.REMOTE);
        job.setEmploymentType(EmploymentType.FULL_TIME);
        job.setSourceType(JobSourceType.EMPLOYER);
        job.setStatus(JobStatus.ACTIVE);
        job.setSkills(skills);
        return jobRepository.save(job).getId();
    }

    private record EmployerSetup(Employer employer, String token) {}
}
