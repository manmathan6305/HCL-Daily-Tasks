package com.hcl.validation.books.repository;

import com.hcl.validation.books.model.BookEntity;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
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
        save(new BookEntity(null, "978-0000000019", "Java Platform Handbook", "A. Narayanan",
                "Java", 5, 3, "editorial@hclpress.local", LocalDate.of(2027, 6, 1), Instant.now()));
        save(new BookEntity(null, "978-0000000026", "Spring Architecture Notes", "R. Kulkarni",
                "Spring", 4, 2, "spring@hclpress.local", LocalDate.of(2027, 7, 15), Instant.now()));
        save(new BookEntity(null, "978-0000000033", "Relational Ledger Systems", "M. Subramanian",
                "Databases", 6, 4, "data@hclpress.local", LocalDate.of(2027, 8, 20), Instant.now()));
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
        String normalized = normalizeIsbn(isbn);
        return store.values().stream()
                .filter(b -> normalizeIsbn(b.getIsbn()).equals(normalized))
                .findFirst();
    }

    public List<BookEntity> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(BookEntity::getId))
                .toList();
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }

    private String normalizeIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]+", "");
    }
}
