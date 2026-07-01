package com.hirelens.employer.repository;

import com.hirelens.employer.entity.Employer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployerRepository extends JpaRepository<Employer, Long> {

    Optional<Employer> findByUser_Id(Long userId);

    Optional<Employer> findByUser_IdAndActiveTrue(Long userId);

    boolean existsByUser_IdAndActiveTrue(Long userId);
}
