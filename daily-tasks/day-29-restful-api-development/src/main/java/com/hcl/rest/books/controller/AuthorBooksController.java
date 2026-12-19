package com.hcl.rest.books.controller;

import com.hcl.rest.books.dto.AuthorResponse;
import com.hcl.rest.books.dto.BookResponse;
import com.hcl.rest.books.dto.CreateBookRequest;
import com.hcl.rest.books.service.BookService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Day 29 Hands-On Nested Resource Controller:
 * Exposes /api/v1/authors/{authorId}/books with JSON/XML content negotiation.
 */
@RestController
@RequestMapping("/api/v1/authors")
public class AuthorBooksController {

    private final BookService bookService;

    public AuthorBooksController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<AuthorResponse>> listAuthors() {
        return ResponseEntity.ok(bookService.listAuthors());
    }

    @GetMapping(
            value = "/{authorId}",
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AuthorResponse> getAuthor(@PathVariable Long authorId) {
        return ResponseEntity.ok(bookService.getAuthorById(authorId));
    }

    @GetMapping(
            value = "/{authorId}/books",
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<BookResponse>> getAuthorBooks(
            @PathVariable Long authorId,
            @RequestParam(required = false) Boolean available) {
        return ResponseEntity.ok(bookService.getBooksByAuthor(authorId, available));
    }

    @PostMapping(
            value = "/{authorId}/books",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<BookResponse> createBookForAuthor(
            @PathVariable Long authorId,
            @RequestBody CreateBookRequest request) {
        BookResponse created = bookService.createBookForAuthor(authorId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/books/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
