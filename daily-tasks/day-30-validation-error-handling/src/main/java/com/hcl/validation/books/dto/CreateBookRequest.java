package com.hcl.validation.books.dto;

import com.hcl.validation.books.validation.CopyCountAware;
import com.hcl.validation.books.validation.ValidCopyCounts;
import com.hcl.validation.books.validation.ValidIsbn;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidCopyCounts
public record CreateBookRequest(
        @NotBlank(message = "ISBN is required.")
        @ValidIsbn
        String isbn,

        @NotBlank(message = "Title is required.")
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters.")
        String title,

        @NotBlank(message = "Author is required.")
        @Size(min = 2, max = 80, message = "Author must be between 2 and 80 characters.")
        String author,

        @NotBlank(message = "Category is required.")
        @Size(min = 2, max = 40, message = "Category must be between 2 and 40 characters.")
        String category,

        @NotNull(message = "totalCopies is required.")
        @Positive(message = "totalCopies must be greater than 0.")
        Integer totalCopies,

        @NotNull(message = "availableCopies is required.")
        @Min(value = 0, message = "availableCopies cannot be negative.")
        Integer availableCopies,

        @Email(message = "publisherEmail must be a valid email address.")
        String publisherEmail,

        @Future(message = "nextAuditDate must be in the future.")
        LocalDate nextAuditDate
) implements CopyCountAware {
}
