package com.hcl.rest.books.dto;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        String category,
        int totalCopies,
        int availableCopies,
        boolean available
) {
}
