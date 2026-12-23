package com.hcl.jpapart2.books.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BorrowBookRequest(
        @NotBlank @Size(min = 2, max = 80) String borrowerName,
        boolean simulateFailureAfterSave
) {
}
