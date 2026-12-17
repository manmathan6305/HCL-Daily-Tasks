package com.hcl.rest.books.dto;

public record UpdateBookRequest(
        String isbn,
        String title,
        String author,
        String category,
        Integer totalCopies,
        Integer availableCopies
) {
}
