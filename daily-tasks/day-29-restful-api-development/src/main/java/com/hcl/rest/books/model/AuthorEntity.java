package com.hcl.rest.books.model;

/**
 * Internal domain entity representing an author.
 */
public class AuthorEntity {

    private final Long id;
    private final String name;
    private final String country;
    private final String focusArea;

    public AuthorEntity(Long id, String name, String country, String focusArea) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.focusArea = focusArea;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getFocusArea() {
        return focusArea;
    }
}
