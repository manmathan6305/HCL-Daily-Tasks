package com.hcl.jpapart2.books.dto;

import java.time.Instant;

public record BorrowResponse(
        Long borrowId,
        Long bookId,
        String bookTitle,
        String borrowerName,
        int remainingAvailableCopies,
        String status,
        Instant borrowedAt
) {
}
