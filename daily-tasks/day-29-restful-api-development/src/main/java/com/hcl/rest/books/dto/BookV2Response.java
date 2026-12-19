package com.hcl.rest.books.dto;

/**
 * Header-versioned v2 representation demonstrating X-API-Version: 2 negotiation.
 */
public record BookV2Response(
        String apiVersion,
        Long id,
        String isbn,
        String title,
        String category,
        int totalCopies,
        int availableCopies,
        boolean available,
        AuthorResponse authorDetails,
        String authorBooksUri
) {
}
