package com.hcl.security.books;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    public record CreateBookRequest(@NotBlank String isbn, @NotBlank String title, @NotBlank String author, @Min(1) int availableCopies) {}
    public record BookDto(Long id, String isbn, String title, String author, int availableCopies) {}

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<List<BookDto>> listBooks() {
        return ResponseEntity.ok(repository.findAll().stream()
                .map(b -> new BookDto(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getAvailableCopies()))
                .toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BookDto> createBook(@Valid @RequestBody CreateBookRequest req) {
        BookEntity saved = repository.save(new BookEntity(req.isbn(), req.title(), req.author(), req.availableCopies()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BookDto(saved.getId(), saved.getIsbn(), saved.getTitle(), saved.getAuthor(), saved.getAvailableCopies()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
