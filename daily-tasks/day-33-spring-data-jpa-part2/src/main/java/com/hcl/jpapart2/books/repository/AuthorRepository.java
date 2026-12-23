package com.hcl.jpapart2.books.repository;

import com.hcl.jpapart2.books.model.AuthorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<AuthorEntity, Long> {

    @Query("SELECT a FROM AuthorEntity a LEFT JOIN FETCH a.books WHERE a.id = :id")
    Optional<AuthorEntity> findByIdWithBooks(@Param("id") Long id);
}
