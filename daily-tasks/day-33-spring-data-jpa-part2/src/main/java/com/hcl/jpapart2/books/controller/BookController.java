package com.hcl.jpapart2.books.controller;

import com.hcl.jpapart2.books.dto.AuthorWithBooksResponse;
import com.hcl.jpapart2.books.dto.BookResponse;
import com.hcl.jpapart2.books.dto.BorrowBookRequest;
import com.hcl.jpapart2.books.dto.BorrowResponse;
import com.hcl.jpapart2.books.dto.CreateBookRequest;
import com.hcl.jpapart2.books.dto.UpdateBookTitleRequest;
import com.hcl.jpapart2.books.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/v1")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public ResponseEntity<Page<BookResponse>> listBooksPaged(
            @RequestParam(required = false) String author,
            @PageableDefault(size = 5, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(bookService.listPaged(author, pageable));
    }

    @GetMapping("/books/with-details")
    public ResponseEntity<List<BookResponse>> listBooksWithAuthorAndCategoriesFetchJoin() {
        return ResponseEntity.ok(bookService.listAllWithDetailsFetchJoin());
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<BookResponse> getBook(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(bookService.getById(id));
    }

    @GetMapping("/authors/{authorId}/books")
    public ResponseEntity<AuthorWithBooksResponse> getAuthorWithBooks(@PathVariable @Positive Long authorId) {
        return ResponseEntity.ok(bookService.getAuthorWithBooks(authorId));
    }

    @PostMapping("/books")
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = bookService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<BookResponse> updateBookOptimistic(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateBookTitleRequest request) {
        return ResponseEntity.ok(bookService.updateWithOptimisticLock(id, request));
    }

    @PostMapping("/books/{id}/borrow")
    public ResponseEntity<BorrowResponse> borrowBook(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BorrowBookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.borrowBook(id, request));
    }
}
