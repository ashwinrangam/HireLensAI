package com.hirelens.ai.repository;

import com.hirelens.ai.entity.AiEntity;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class AiRepository {

    public Optional<AiEntity> findById(Long id) {
        return Optional.empty();
    }
}
