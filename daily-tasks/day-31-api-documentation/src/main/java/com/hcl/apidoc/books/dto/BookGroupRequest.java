package com.hcl.apidoc.books.dto;

import com.hcl.apidoc.books.validation.ValidIsbn;
import com.hcl.apidoc.common.ValidationGroups.OnCreate;
import com.hcl.apidoc.common.ValidationGroups.OnUpdate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Book DTO demonstrating Bean Validation groups (OnCreate rejects id, OnUpdate requires id)")
public record BookGroupRequest(
        @Schema(description = "Book ID (must be omitted on OnCreate, required and positive on OnUpdate)", example = "1")
        @Null(groups = OnCreate.class, message = "id must be omitted when creating a book.")
        @NotNull(groups = OnUpdate.class, message = "id is required when updating a book.")
        @Positive(groups = OnUpdate.class, message = "id must be positive.")
        Long id,

        @Schema(description = "Valid ISBN-10 or ISBN-13", example = "978-0134685991", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(groups = { OnCreate.class, OnUpdate.class }, message = "ISBN is required.")
        @ValidIsbn(groups = { OnCreate.class, OnUpdate.class })
        String isbn,

        @Schema(description = "Book title", example = "Effective Java", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(groups = { OnCreate.class, OnUpdate.class }, message = "Title is required.")
        @Size(min = 2, max = 120, groups = { OnCreate.class, OnUpdate.class })
        String title
) {
}
