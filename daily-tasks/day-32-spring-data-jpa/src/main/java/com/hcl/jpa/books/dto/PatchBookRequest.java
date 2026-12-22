package com.hcl.jpa.books.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PatchBookRequest(
        @Size(min = 2, max = 120) String title,
        @Size(min = 2, max = 40) String category,
        @Positive Integer totalCopies,
        @Min(0) Integer availableCopies
) {
}
