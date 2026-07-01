package com.hirelens.integration.ats.repository;

import com.hirelens.integration.ats.AtsConnectionStatus;
import com.hirelens.integration.ats.AtsProvider;
import com.hirelens.integration.ats.entity.AtsConnectionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtsConnectionRepository extends JpaRepository<AtsConnectionEntity, Long> {

    List<AtsConnectionEntity> findByEmployerIdOrderByCreatedAtDesc(Long employerId);

    Optional<AtsConnectionEntity> findByIdAndEmployerId(Long id, Long employerId);

    Optional<AtsConnectionEntity> findByEmployerIdAndProviderAndStatus(
            Long employerId, AtsProvider provider, AtsConnectionStatus status);
}
