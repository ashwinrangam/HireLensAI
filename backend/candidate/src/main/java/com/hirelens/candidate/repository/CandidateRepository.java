package com.hirelens.candidate.repository;

import com.hirelens.candidate.entity.Candidate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    Optional<Candidate> findByUser_Id(Long userId);

    Optional<Candidate> findByUser_IdAndActiveTrue(Long userId);

    boolean existsByUser_IdAndActiveTrue(Long userId);

    List<Candidate> findByActiveTrue();
}
