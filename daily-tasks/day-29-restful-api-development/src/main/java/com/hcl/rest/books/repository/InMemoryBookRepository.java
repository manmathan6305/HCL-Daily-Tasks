package com.hcl.rest.books.repository;

import com.hcl.rest.books.model.BookEntity;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookRepository {

    private final Map<Long, BookEntity> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public InMemoryBookRepository() {
        seedInitialBooks();
    }

    private void seedInitialBooks() {
        save(new BookEntity(null, 1L, "978-0134685991", "Effective Java", "Joshua Bloch",
                "Java", 5, 3, "Core Java shelf A1", Instant.now(), Instant.now()));
        save(new BookEntity(null, 1L, "978-0321336781", "Java Puzzlers", "Joshua Bloch",
                "Java", 3, 2, "Core Java shelf A2", Instant.now(), Instant.now()));
        save(new BookEntity(null, 2L, "978-1617294945", "Spring in Action", "Craig Walls",
                "Spring", 4, 2, "Spring Boot shelf B2", Instant.now(), Instant.now()));
        save(new BookEntity(null, 3L, "978-0132350884", "Clean Code", "Robert C. Martin",
                "Architecture", 3, 0, "All copies checked out", Instant.now(), Instant.now()));
        save(new BookEntity(null, 4L, "978-1491950357", "Designing Data-Intensive Applications",
                "Martin Kleppmann", "Databases", 6, 4, "Distributed systems shelf C1", Instant.now(), Instant.now()));
    }

    public BookEntity save(BookEntity entity) {
        if (entity.getId() == null) {
            entity.setId(sequence.incrementAndGet());
        }
        store.put(entity.getId(), entity);
        return entity;
    }

    public Optional<BookEntity> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<BookEntity> findByIsbn(String isbn) {
        return store.values().stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst();
    }

    public List<BookEntity> findByAuthorId(Long authorId) {
        return store.values().stream()
                .filter(b -> authorId.equals(b.getAuthorId()))
                .sorted(Comparator.comparing(BookEntity::getId))
                .toList();
    }

    public List<BookEntity> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(BookEntity::getId))
                .toList();
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
