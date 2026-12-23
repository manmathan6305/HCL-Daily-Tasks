package com.hcl.jpapart2.books.dto;

import java.util.List;

public record BookResponse(
        Long id,
        Long authorId,
        String authorName,
        String isbn,
        String title,
        int totalCopies,
        int availableCopies,
        Long version,
        List<String> categories
) {
}
