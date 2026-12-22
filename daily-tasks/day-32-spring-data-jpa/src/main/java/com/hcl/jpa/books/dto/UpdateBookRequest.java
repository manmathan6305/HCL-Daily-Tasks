package com.hcl.jpa.books.dto;

import com.hcl.jpa.books.validation.CopyCountAware;
import com.hcl.jpa.books.validation.ValidCopyCounts;
import com.hcl.jpa.books.validation.ValidIsbn;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidCopyCounts
public record UpdateBookRequest(
        @NotBlank(message = "ISBN is required.") @ValidIsbn String isbn,
        @NotBlank(message = "Title is required.") @Size(min = 2, max = 120) String title,
        @NotBlank(message = "Author is required.") @Size(min = 2, max = 80) String author,
        @NotBlank(message = "Category is required.") @Size(min = 2, max = 40) String category,
        @NotNull(message = "totalCopies is required.") @Positive Integer totalCopies,
        @NotNull(message = "availableCopies is required.") @Min(0) Integer availableCopies,
        @Email String publisherEmail,
        @Future LocalDate nextAuditDate
) implements CopyCountAware {
}
