package com.hcl.jpa.books.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "isbn", nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "author", nullable = false, length = 80)
    private String author;

    @Column(name = "category", nullable = false, length = 40)
    private String category;

    @Column(name = "total_copies", nullable = false)
    private int totalCopies;

    @Column(name = "available_copies", nullable = false)
    private int availableCopies;

    @Column(name = "publisher_email", length = 120)
    private String publisherEmail;

    @Column(name = "next_audit_date")
    private LocalDate nextAuditDate;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected BookEntity() {
    }

    public BookEntity(
            Long id,
            String isbn,
            String title,
            String author,
            String category,
            int totalCopies,
            int availableCopies,
            String publisherEmail,
            LocalDate nextAuditDate,
            Instant updatedAt) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.publisherEmail = publisherEmail;
        this.nextAuditDate = nextAuditDate;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    @PreUpdate
    void touchUpdatedAt() {
        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
    public String getPublisherEmail() { return publisherEmail; }
    public void setPublisherEmail(String publisherEmail) { this.publisherEmail = publisherEmail; }
    public LocalDate getNextAuditDate() { return nextAuditDate; }
    public void setNextAuditDate(LocalDate nextAuditDate) { this.nextAuditDate = nextAuditDate; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
