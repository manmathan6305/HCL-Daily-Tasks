package com.hcl.rest.books.model;

import java.time.Instant;

/**
 * Internal domain entity for a book linked to an AuthorEntity via authorId.
 */
public class BookEntity {

    private Long id;
    private Long authorId;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private int totalCopies;
    private int availableCopies;
    private String internalCatalogNotes;
    private Instant createdAt;
    private Instant updatedAt;

    public BookEntity(
            Long id,
            Long authorId,
            String isbn,
            String title,
            String author,
            String category,
            int totalCopies,
            int availableCopies,
            String internalCatalogNotes,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.authorId = authorId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.internalCatalogNotes = internalCatalogNotes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public String getInternalCatalogNotes() {
        return internalCatalogNotes;
    }

    public void setInternalCatalogNotes(String internalCatalogNotes) {
        this.internalCatalogNotes = internalCatalogNotes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
