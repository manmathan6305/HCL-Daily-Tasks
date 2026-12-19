package com.hcl.rest.books.dto;

public record UpdateBookRequest(
        Long authorId,
        String isbn,
        String title,
        String author,
        String category,
        Integer totalCopies,
        Integer availableCopies
) {
}
