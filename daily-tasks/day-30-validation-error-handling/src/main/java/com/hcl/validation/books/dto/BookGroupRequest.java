package com.hcl.validation.books.dto;

import com.hcl.validation.books.validation.ValidIsbn;
import com.hcl.validation.common.ValidationGroups.OnCreate;
import com.hcl.validation.common.ValidationGroups.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Demonstrates Bean Validation Groups (OnCreate vs OnUpdate) on a single DTO.
 */
public record BookGroupRequest(
        @Null(groups = OnCreate.class, message = "id must be omitted when creating a book.")
        @NotNull(groups = OnUpdate.class, message = "id is required when updating a book.")
        @Positive(groups = OnUpdate.class, message = "id must be positive.")
        Long id,

        @NotBlank(groups = { OnCreate.class, OnUpdate.class }, message = "ISBN is required.")
        @ValidIsbn(groups = { OnCreate.class, OnUpdate.class })
        String isbn,

        @NotBlank(groups = { OnCreate.class, OnUpdate.class }, message = "Title is required.")
        @Size(min = 2, max = 120, groups = { OnCreate.class, OnUpdate.class })
        String title
) {
}
