package com.hirelens.candidate.repository;

import com.hirelens.candidate.entity.Resume;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    List<Resume> findByCandidateId(Long candidateId);

    List<Resume> findByCandidateIdAndActiveTrue(Long candidateId);

    Optional<Resume> findByIdAndActiveTrue(Long id);
}
