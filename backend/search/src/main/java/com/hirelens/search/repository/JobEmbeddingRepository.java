package com.hirelens.search.repository;

import com.hirelens.search.entity.JobEmbedding;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobEmbeddingRepository extends JpaRepository<JobEmbedding, Long> {

    Optional<JobEmbedding> findByJobId(Long jobId);

    List<JobEmbedding> findByJobIdIn(Collection<Long> jobIds);
}
