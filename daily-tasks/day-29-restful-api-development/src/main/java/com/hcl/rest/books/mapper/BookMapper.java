package com.hcl.rest.books.mapper;

import com.hcl.rest.books.dto.AuthorResponse;
import com.hcl.rest.books.dto.BookResponse;
import com.hcl.rest.books.dto.BookV2Response;
import com.hcl.rest.books.dto.CreateBookRequest;
import com.hcl.rest.books.dto.UpdateBookRequest;
import com.hcl.rest.books.model.AuthorEntity;
import com.hcl.rest.books.model.BookEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class BookMapper {

    public BookEntity toEntity(Long resolvedAuthorId, String resolvedAuthorName, CreateBookRequest request) {
        Instant now = Instant.now();
        return new BookEntity(
                null,
                resolvedAuthorId,
                request.isbn().trim(),
                request.title().trim(),
                resolvedAuthorName,
                request.category().trim(),
                request.totalCopies(),
                request.availableCopies(),
                "Imported via REST API",
                now,
                now
        );
    }

    public void applyFullUpdate(
            BookEntity entity, Long resolvedAuthorId, String resolvedAuthorName, UpdateBookRequest request) {
        entity.setAuthorId(resolvedAuthorId);
        entity.setAuthor(resolvedAuthorName);
        entity.setIsbn(request.isbn().trim());
        entity.setTitle(request.title().trim());
        entity.setCategory(request.category().trim());
        entity.setTotalCopies(request.totalCopies());
        entity.setAvailableCopies(request.availableCopies());
        entity.setUpdatedAt(Instant.now());
    }

    public BookResponse toResponse(BookEntity entity) {
        return new BookResponse(
                entity.getId(),
                entity.getAuthorId(),
                entity.getIsbn(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getCategory(),
                entity.getTotalCopies(),
                entity.getAvailableCopies(),
                entity.getAvailableCopies() > 0
        );
    }

    public AuthorResponse toAuthorResponse(AuthorEntity author) {
        return new AuthorResponse(
                author.getId(),
                author.getName(),
                author.getCountry(),
                author.getFocusArea()
        );
    }

    public BookV2Response toV2Response(BookEntity book, AuthorEntity author) {
        return new BookV2Response(
                "v2",
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getCategory(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getAvailableCopies() > 0,
                toAuthorResponse(author),
                "/api/v1/authors/" + author.getId() + "/books"
        );
    }
}
