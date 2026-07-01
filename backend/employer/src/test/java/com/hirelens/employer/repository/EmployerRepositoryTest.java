package com.hirelens.employer.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.auth.entity.Role;
import com.hirelens.auth.entity.User;
import com.hirelens.auth.repository.UserRepository;
import com.hirelens.employer.entity.Company;
import com.hirelens.employer.entity.CompanySize;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.entity.EmployerAccountStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = EmployerRepositoryTestApplication.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmployerRepositoryTest {

    @Autowired private TestEntityManager entityManager;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private EmployerRepository employerRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void savesCompanyAndEmployerRelationship() {
        Company company = new Company();
        company.setName("HireLens Labs");
        company.setWebsite("https://hirelens.dev");
        company.setIndustry("Technology");
        company.setCompanySize(CompanySize.MEDIUM);
        company.setLocation("San Francisco");
        company = companyRepository.save(company);

        User user = new User();
        user.setEmail("employer@hirelens.dev");
        user.setPasswordHash("hashed-password");
        user.setRole(Role.EMPLOYER_ADMIN);
        user = userRepository.save(user);

        Employer employer = new Employer();
        employer.setUser(user);
        employer.setCompany(company);
        employer.setJobTitle("Head of Talent");
        employer.setDepartment("HR");
        employer.setAccountStatus(EmployerAccountStatus.ACTIVE);
        employerRepository.save(employer);

        entityManager.flush();
        entityManager.clear();

        assertThat(employerRepository.findByUser_Id(user.getId())).isPresent();
        assertThat(companyRepository.findById(company.getId())).isPresent();
    }
}
