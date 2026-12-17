package com.hcl.rest.books.dto;

public record PatchBookRequest(
        String title,
        String category,
        Integer totalCopies,
        Integer availableCopies
) {
}
