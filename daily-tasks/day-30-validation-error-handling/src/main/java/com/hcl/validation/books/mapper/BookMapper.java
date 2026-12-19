package com.hcl.validation.books.mapper;

import com.hcl.validation.books.dto.BookResponse;
import com.hcl.validation.books.dto.CreateBookRequest;
import com.hcl.validation.books.dto.UpdateBookRequest;
import com.hcl.validation.books.model.BookEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class BookMapper {

    public BookEntity toEntity(CreateBookRequest request) {
        return new BookEntity(
                null,
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.totalCopies(),
                request.availableCopies(),
                request.publisherEmail(),
                request.nextAuditDate(),
                Instant.now()
        );
    }

    public void applyUpdate(BookEntity entity, UpdateBookRequest request) {
        entity.setIsbn(request.isbn().trim());
        entity.setTitle(request.title().trim());
        entity.setAuthor(request.author().trim());
        entity.setCategory(request.category().trim());
        entity.setTotalCopies(request.totalCopies());
        entity.setAvailableCopies(request.availableCopies());
        entity.setPublisherEmail(request.publisherEmail());
        entity.setNextAuditDate(request.nextAuditDate());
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
                entity.getAvailableCopies() > 0,
                entity.getPublisherEmail(),
                entity.getNextAuditDate()
        );
    }
}
