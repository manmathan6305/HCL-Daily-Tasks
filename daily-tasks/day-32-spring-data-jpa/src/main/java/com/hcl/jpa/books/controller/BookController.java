package com.hcl.jpa.books.controller;

import com.hcl.jpa.books.dto.BookResponse;
import com.hcl.jpa.books.dto.CreateBookRequest;
import com.hcl.jpa.books.dto.PatchBookRequest;
import com.hcl.jpa.books.dto.UpdateBookRequest;
import com.hcl.jpa.books.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
            @RequestParam(required = false) @Size(min = 2, max = 80) String title,
            @RequestParam(required = false) @Size(min = 2, max = 80) String author,
            @RequestParam(required = false) @Size(min = 2, max = 40) String category) {
        return ResponseEntity.ok(bookService.search(title, author, category));
    }

    @GetMapping("/by-author")
    public ResponseEntity<List<BookResponse>> findByAuthor(
            @RequestParam @NotBlank(message = "author query parameter is required.") String author) {
        return ResponseEntity.ok(bookService.findByAuthor(author));
    }

    @GetMapping("/available")
    public ResponseEntity<List<BookResponse>> findAvailable() {
        return ResponseEntity.ok(bookService.findAvailable());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(@PathVariable @Positive Long id) {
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
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateBookRequest request) {
        return ResponseEntity.ok(bookService.update(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<BookResponse> patchBook(
            @PathVariable @Positive Long id,
            @Valid @RequestBody PatchBookRequest request) {
        return ResponseEntity.ok(bookService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable @Positive Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
