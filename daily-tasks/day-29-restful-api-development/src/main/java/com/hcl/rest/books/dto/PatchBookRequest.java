package com.hcl.rest.books.dto;

/**
 * Partial update payload for PATCH /api/v1/books/{id}.
 * Any null field is left unchanged on the target resource.
 */
public record PatchBookRequest(
        String title,
        String category,
        Integer totalCopies,
        Integer availableCopies
) {
}
