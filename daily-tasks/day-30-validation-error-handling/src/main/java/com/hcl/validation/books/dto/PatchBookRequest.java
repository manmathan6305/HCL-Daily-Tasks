package com.hcl.validation.books.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PatchBookRequest(
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters.")
        String title,

        @Size(min = 2, max = 40, message = "Category must be between 2 and 40 characters.")
        String category,

        @Positive(message = "totalCopies must be greater than 0.")
        Integer totalCopies,

        @Min(value = 0, message = "availableCopies cannot be negative.")
        Integer availableCopies
) {
}
