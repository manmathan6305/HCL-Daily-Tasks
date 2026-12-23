package com.hcl.jpapart2.books.repository;

import com.hcl.jpapart2.books.model.BookEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    boolean existsByIsbn(String isbn);

    /**
     * Fetch join fixing N+1 for full list including Author and Categories.
     */
    @Query("""
            SELECT DISTINCT b FROM BookEntity b
            JOIN FETCH b.author
            LEFT JOIN FETCH b.categories
            ORDER BY b.id ASC
            """)
    List<BookEntity> findAllWithAuthorAndCategories();

    /**
     * Paginated & sorted listing with single-query JOIN FETCH on @ManyToOne Author (zero N+1, DB-level LIMIT/OFFSET).
     */
    @Query(
            value = "SELECT b FROM BookEntity b JOIN FETCH b.author WHERE (:authorName IS NULL OR LOWER(b.author.name) LIKE LOWER(CONCAT('%', :authorName, '%')))",
            countQuery = "SELECT COUNT(b) FROM BookEntity b WHERE (:authorName IS NULL OR LOWER(b.author.name) LIKE LOWER(CONCAT('%', :authorName, '%')))"
    )
    Page<BookEntity> findAllPagedWithAuthor(@Param("authorName") String authorName, Pageable pageable);

    @EntityGraph(attributePaths = { "author", "categories" })
    Optional<BookEntity> findWithDetailsById(Long id);
}
