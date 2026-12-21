package com.hcl.apidoc.books.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Book resource representation returned by the API")
public record BookResponse(
        @Schema(description = "Unique book identifier", example = "1")
        Long id,

        @Schema(description = "ISBN-10 or ISBN-13", example = "978-0000000019")
        String isbn,

        @Schema(description = "Book title", example = "Java Platform Handbook")
        String title,

        @Schema(description = "Primary author", example = "A. Narayanan")
        String author,

        @Schema(description = "Catalog category", example = "Java")
        String category,

        @Schema(description = "Total copies owned", example = "5")
        int totalCopies,

        @Schema(description = "Copies currently available to borrow", example = "3")
        int availableCopies,

        @Schema(description = "Computed availability flag (availableCopies > 0)", example = "true")
        boolean available,

        @Schema(description = "Publisher contact email", example = "editorial@hclpress.local")
        String publisherEmail,

        @Schema(description = "Scheduled next audit date", example = "2027-06-01")
        LocalDate nextAuditDate
) {
}
