package com.hcl.rest.books.repository;

import com.hcl.rest.books.model.AuthorEntity;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryAuthorRepository {

    private final Map<Long, AuthorEntity> store = new ConcurrentHashMap<>();

    public InMemoryAuthorRepository() {
        store.put(1L, new AuthorEntity(1L, "Joshua Bloch", "USA", "Core Java & API Design"));
        store.put(2L, new AuthorEntity(2L, "Craig Walls", "USA", "Spring Ecosystem"));
        store.put(3L, new AuthorEntity(3L, "Robert C. Martin", "USA", "Clean Architecture"));
        store.put(4L, new AuthorEntity(4L, "Martin Kleppmann", "UK", "Distributed Data Systems"));
    }

    public Optional<AuthorEntity> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<AuthorEntity> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(AuthorEntity::getId))
                .toList();
    }
}
