package com.hcl.rest.books.mapper;

import com.hcl.rest.books.dto.BookResponse;
import com.hcl.rest.books.dto.CreateBookRequest;
import com.hcl.rest.books.dto.UpdateBookRequest;
import com.hcl.rest.books.model.BookEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Mapping layer translating between external DTO records and internal BookEntity objects.
 */
@Component
public class BookMapper {

    public BookEntity toEntity(CreateBookRequest request) {
        Instant now = Instant.now();
        return new BookEntity(
                null,
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.totalCopies(),
                request.availableCopies(),
                "Imported via REST API",
                now,
                now
        );
    }

    public void applyFullUpdate(BookEntity entity, UpdateBookRequest request) {
        entity.setIsbn(request.isbn().trim());
        entity.setTitle(request.title().trim());
        entity.setAuthor(request.author().trim());
        entity.setCategory(request.category().trim());
        entity.setTotalCopies(request.totalCopies());
        entity.setAvailableCopies(request.availableCopies());
        entity.setUpdatedAt(Instant.now());
    }

    public BookResponse toResponse(BookEntity entity) {
        return new BookResponse(
                entity.getId(),
                entity.getIsbn(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getCategory(),
                entity.getTotalCopies(),
                entity.getAvailableCopies(),
                entity.getAvailableCopies() > 0
        );
    }
}
