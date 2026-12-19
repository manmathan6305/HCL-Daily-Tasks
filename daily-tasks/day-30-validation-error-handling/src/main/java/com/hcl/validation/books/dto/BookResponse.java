package com.hcl.validation.books.dto;

import java.time.LocalDate;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        String category,
        int totalCopies,
        int availableCopies,
        boolean available,
        String publisherEmail,
        LocalDate nextAuditDate
) {
}
