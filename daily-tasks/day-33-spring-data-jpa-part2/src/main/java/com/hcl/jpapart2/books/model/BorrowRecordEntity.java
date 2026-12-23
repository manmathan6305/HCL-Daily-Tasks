package com.hcl.jpapart2.books.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "borrow_records")
public class BorrowRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @Column(name = "borrower_name", nullable = false, length = 80)
    private String borrowerName;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "borrowed_at", nullable = false)
    private Instant borrowedAt;

    protected BorrowRecordEntity() {
    }

    public BorrowRecordEntity(BookEntity book, String borrowerName, String status, Instant borrowedAt) {
        this.book = book;
        this.borrowerName = borrowerName;
        this.status = status;
        this.borrowedAt = borrowedAt;
    }

    public Long getId() { return id; }
    public BookEntity getBook() { return book; }
    public String getBorrowerName() { return borrowerName; }
    public String getStatus() { return status; }
    public Instant getBorrowedAt() { return borrowedAt; }
}
