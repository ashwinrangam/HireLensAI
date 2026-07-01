package com.hirelens.integration.repository;

import com.hirelens.integration.entity.IntegrationEntity;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class IntegrationRepository {

    public Optional<IntegrationEntity> findById(Long id) {
        return Optional.empty();
    }
}
