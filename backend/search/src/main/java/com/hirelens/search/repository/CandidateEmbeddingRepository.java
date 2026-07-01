package com.hirelens.search.repository;

import com.hirelens.search.entity.CandidateEmbedding;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateEmbeddingRepository extends JpaRepository<CandidateEmbedding, Long> {

    Optional<CandidateEmbedding> findByCandidateId(Long candidateId);
}
