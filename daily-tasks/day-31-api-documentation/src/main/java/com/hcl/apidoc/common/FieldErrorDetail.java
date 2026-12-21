package com.hcl.apidoc.common;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Field or cross-field validation error detail")
public record FieldErrorDetail(
        @Schema(description = "Name of the invalid field or request parameter", example = "isbn")
        String field,

        @Schema(description = "Rejected input value", example = "978-0134685990")
        Object rejectedValue,

        @Schema(description = "Human-readable validation message", example = "Invalid ISBN-10 or ISBN-13 format or check digit.")
        String message
) {
}
