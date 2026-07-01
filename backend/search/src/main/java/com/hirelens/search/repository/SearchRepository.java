package com.hirelens.search.repository;

import com.hirelens.search.entity.SearchEntity;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class SearchRepository {

    public Optional<SearchEntity> findById(Long id) {
        return Optional.empty();
    }
}
