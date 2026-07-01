package com.hirelens.candidate.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.CandidateProfileStatus;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeFileType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = CandidateRepositoryTestApplication.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CandidateRepositoryTest {

    @Autowired private TestEntityManager entityManager;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void savesCandidateAndResumeRelationships() {
        User user = new User();
        user.setEmail("candidate@hirelens.dev");
        user.setPasswordHash("hashed-password");
        user.setRole(Role.CANDIDATE);
        user = userRepository.save(user);

        Candidate candidate = new Candidate();
        candidate.setUser(user);
        candidate.setFirstName("Alex");
        candidate.setLastName("Rivera");
        candidate.setHeadline("Backend Engineer");
        candidate.setLocation("Remote");
        candidate.getSkills().add("Java");
        candidate.setProfileStatus(CandidateProfileStatus.ACTIVE);
        candidate = candidateRepository.save(candidate);

        Resume resume = new Resume();
        resume.setCandidate(candidate);
        resume.setFileName("alex-resume.pdf");
        resume.setFileUrl("hirelens-documents/resumes/alex-resume.pdf");
        resume.setFileType(ResumeFileType.PDF);
        resumeRepository.save(resume);

        entityManager.flush();
        entityManager.clear();

        assertThat(candidateRepository.findByUser_Id(user.getId())).isPresent();
        assertThat(resumeRepository.findByCandidateId(candidate.getId())).hasSize(1);
    }
}
