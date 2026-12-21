package com.hcl.apidoc.books.dto;

import com.hcl.apidoc.books.validation.CopyCountAware;
import com.hcl.apidoc.books.validation.ValidCopyCounts;
import com.hcl.apidoc.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Request payload for registering a new book in the library catalog")
@ValidCopyCounts
public record CreateBookRequest(
        @Schema(description = "Valid ISBN-10 or ISBN-13 with check digit", example = "978-0134685991", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "ISBN is required.")
        @ValidIsbn
        String isbn,

        @Schema(description = "Book title (2-120 chars)", example = "Effective Java", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Title is required.")
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters.")
        String title,

        @Schema(description = "Primary author name (2-80 chars)", example = "Joshua Bloch", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Author is required.")
        @Size(min = 2, max = 80, message = "Author must be between 2 and 80 characters.")
        String author,

        @Schema(description = "Catalog category (2-40 chars)", example = "Java", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Category is required.")
        @Size(min = 2, max = 40, message = "Category must be between 2 and 40 characters.")
        String category,

        @Schema(description = "Total inventory copies (> 0)", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "totalCopies is required.")
        @Positive(message = "totalCopies must be greater than 0.")
        Integer totalCopies,

        @Schema(description = "Currently available copies (0 <= availableCopies <= totalCopies)", example = "4", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "availableCopies is required.")
        @Min(value = 0, message = "availableCopies cannot be negative.")
        Integer availableCopies,

        @Schema(description = "Publisher contact email", example = "books@addisonwesley.com")
        @Email(message = "publisherEmail must be a valid email address.")
        String publisherEmail,

        @Schema(description = "Next scheduled physical audit date (must be in the future)", example = "2028-05-01")
        @Future(message = "nextAuditDate must be in the future.")
        LocalDate nextAuditDate
) implements CopyCountAware {
}
