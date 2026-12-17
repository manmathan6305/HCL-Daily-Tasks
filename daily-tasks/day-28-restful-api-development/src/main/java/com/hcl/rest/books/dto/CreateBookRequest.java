package com.hcl.rest.books.dto;

public record CreateBookRequest(
        String isbn,
        String title,
        String author,
        String category,
        Integer totalCopies,
        Integer availableCopies
) {
}
