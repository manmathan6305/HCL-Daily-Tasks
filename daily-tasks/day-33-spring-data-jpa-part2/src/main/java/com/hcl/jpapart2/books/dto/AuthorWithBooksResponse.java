package com.hcl.jpapart2.books.dto;

import java.util.List;

public record AuthorWithBooksResponse(
        Long id,
        String name,
        String country,
        String email,
        List<BookResponse> books
) {
}
