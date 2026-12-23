package com.hcl.jpapart2.books.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "borrow_audit_log")
public class BorrowAuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "borrower", nullable = false, length = 80)
    private String borrower;

    @Column(name = "outcome", nullable = false, length = 20)
    private String outcome;

    @Column(name = "message", nullable = false, length = 200)
    private String message;

    @Column(name = "logged_at", nullable = false)
    private Instant loggedAt;

    protected BorrowAuditLogEntity() {
    }

    public BorrowAuditLogEntity(Long bookId, String borrower, String outcome, String message, Instant loggedAt) {
        this.bookId = bookId;
        this.borrower = borrower;
        this.outcome = outcome;
        this.message = message;
        this.loggedAt = loggedAt;
    }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public String getBorrower() { return borrower; }
    public String getOutcome() { return outcome; }
    public String getMessage() { return message; }
    public Instant getLoggedAt() { return loggedAt; }
}
