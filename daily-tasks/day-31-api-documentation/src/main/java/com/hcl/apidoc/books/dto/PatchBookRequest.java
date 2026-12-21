package com.hcl.apidoc.books.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Partial update payload for a book; omitted fields remain unchanged")
public record PatchBookRequest(
        @Schema(description = "Updated book title", example = "Java Platform Handbook (Revised)")
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters.")
        String title,

        @Schema(description = "Updated category", example = "Core Java")
        @Size(min = 2, max = 40, message = "Category must be between 2 and 40 characters.")
        String category,

        @Schema(description = "Updated total copies", example = "8")
        @Positive(message = "totalCopies must be greater than 0.")
        Integer totalCopies,

        @Schema(description = "Updated available copies", example = "2")
        @Min(value = 0, message = "availableCopies cannot be negative.")
        Integer availableCopies
) {
}
