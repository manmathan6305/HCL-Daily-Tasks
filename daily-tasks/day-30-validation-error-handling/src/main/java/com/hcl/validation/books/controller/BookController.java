package com.hcl.validation.books.controller;

import com.hcl.validation.books.dto.BookGroupRequest;
import com.hcl.validation.books.dto.BookResponse;
import com.hcl.validation.books.dto.CreateBookRequest;
import com.hcl.validation.books.dto.PatchBookRequest;
import com.hcl.validation.books.dto.UpdateBookRequest;
import com.hcl.validation.books.service.BookService;
import com.hcl.validation.common.ValidationGroups.OnCreate;
import com.hcl.validation.common.ValidationGroups.OnUpdate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Day 30 Hands-On Task: Books API with Bean Validation (@Valid, @Validated),
 * custom validators (@ValidIsbn, @ValidCopyCounts), and Validation Groups (OnCreate / OnUpdate).
 */
@Validated
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>> listBooks(
            @RequestParam(required = false) @Size(min = 2, max = 80, message = "title filter must be 2-80 chars.") String title,
            @RequestParam(required = false) @Size(min = 2, max = 40, message = "category filter must be 2-40 chars.") String category) {
        return ResponseEntity.ok(bookService.search(title, category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(
            @PathVariable @Positive(message = "id must be a positive number.") Long id) {
        return ResponseEntity.ok(bookService.getById(id));
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = bookService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable @Positive(message = "id must be a positive number.") Long id,
            @Valid @RequestBody UpdateBookRequest request) {
        return ResponseEntity.ok(bookService.update(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<BookResponse> patchBook(
            @PathVariable @Positive(message = "id must be a positive number.") Long id,
            @Valid @RequestBody PatchBookRequest request) {
        return ResponseEntity.ok(bookService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable @Positive(message = "id must be a positive number.") Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/groups")
    public ResponseEntity<BookGroupRequest> validateOnCreateGroup(
            @Validated(OnCreate.class) @RequestBody BookGroupRequest request) {
        return ResponseEntity.ok(request);
    }

    @PutMapping("/groups")
    public ResponseEntity<BookGroupRequest> validateOnUpdateGroup(
            @Validated(OnUpdate.class) @RequestBody BookGroupRequest request) {
        return ResponseEntity.ok(request);
    }
}
