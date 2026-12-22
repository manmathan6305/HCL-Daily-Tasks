package com.hcl.jpa.books.repository;

import com.hcl.jpa.books.model.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    Optional<BookEntity> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    List<BookEntity> findByAuthorContainingIgnoreCase(String author);

    List<BookEntity> findByCategoryIgnoreCase(String category);

    @Query("""
            SELECT b FROM BookEntity b
            WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
              AND (:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%')))
              AND (:category IS NULL OR LOWER(b.category) = LOWER(:category))
            ORDER BY b.id ASC
            """)
    List<BookEntity> searchBooks(
            @Param("title") String title,
            @Param("author") String author,
            @Param("category") String category);

    @Query(value = "SELECT * FROM books WHERE available_copies > 0 ORDER BY available_copies DESC, id ASC", nativeQuery = true)
    List<BookEntity> findAvailableBooksNative();
}
