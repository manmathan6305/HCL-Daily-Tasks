package com.hcl.rest.books.dto;

public record CreateBookRequest(
        Long authorId,
        String isbn,
        String title,
        String author,
        String category,
        Integer totalCopies,
        Integer availableCopies
) {
}
