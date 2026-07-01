package com.hirelens.search.matching.explanation.repository;

import com.hirelens.search.matching.explanation.MatchExplanationAudience;
import com.hirelens.search.matching.explanation.entity.MatchExplanation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchExplanationRepository extends JpaRepository<MatchExplanation, Long> {

    Optional<MatchExplanation> findTopByCandidateIdAndJobIdAndAudienceOrderByVersionDesc(
            Long candidateId, Long jobId, MatchExplanationAudience audience);
}
