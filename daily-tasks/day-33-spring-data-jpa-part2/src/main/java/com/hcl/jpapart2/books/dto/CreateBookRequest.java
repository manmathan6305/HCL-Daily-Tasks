package com.hcl.jpapart2.books.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateBookRequest(
        @NotNull @Positive Long authorId,
        @NotBlank @Size(min = 10, max = 20) String isbn,
        @NotBlank @Size(min = 2, max = 120) String title,
        @NotNull @Positive Integer totalCopies,
        @NotNull @Min(0) Integer availableCopies,
        List<String> categories
) {
}
