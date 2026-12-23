package com.hcl.jpapart2.books.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateBookTitleRequest(
        @NotBlank @Size(min = 2, max = 120) String title,
        @NotNull @Positive Integer totalCopies,
        @NotNull @Min(0) Integer availableCopies,
        @NotNull @Min(0) Long expectedVersion
) {
}
