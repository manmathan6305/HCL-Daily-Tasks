package com.hcl.rest.books.dto;

public record AuthorResponse(
        Long id,
        String name,
        String country,
        String focusArea
) {
}
