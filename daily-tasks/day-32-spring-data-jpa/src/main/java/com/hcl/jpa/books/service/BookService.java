package com.hcl.jpa.books.service;

import com.hcl.jpa.books.dto.BookResponse;
import com.hcl.jpa.books.dto.CreateBookRequest;
import com.hcl.jpa.books.dto.PatchBookRequest;
import com.hcl.jpa.books.dto.UpdateBookRequest;
import com.hcl.jpa.books.mapper.BookMapper;
import com.hcl.jpa.books.model.BookEntity;
import com.hcl.jpa.books.repository.BookRepository;
import com.hcl.jpa.common.DuplicateResourceException;
import com.hcl.jpa.common.InvalidInputException;
import com.hcl.jpa.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BookService {

    private final BookRepository repository;
    private final BookMapper mapper;

    public BookService(BookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> search(String title, String author, String category) {
        String normTitle = (title == null || title.isBlank()) ? null : title.trim();
        String normAuthor = (author == null || author.isBlank()) ? null : author.trim();
        String normCategory = (category == null || category.isBlank()) ? null : category.trim();
        return repository.searchBooks(normTitle, normAuthor, normCategory).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findByAuthor(String author) {
        return repository.findByAuthorContainingIgnoreCase(author.trim()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAvailable() {
        return repository.findAvailableBooksNative().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public BookResponse create(CreateBookRequest request) {
        String isbn = request.isbn().trim();
        if (repository.existsByIsbn(isbn)) {
            throw new DuplicateResourceException("ISBN already exists: " + isbn);
        }
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional
    public BookResponse update(Long id, UpdateBookRequest request) {
        BookEntity existing = findOrThrow(id);
        repository.findByIsbn(request.isbn().trim()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new DuplicateResourceException("ISBN already belongs to another book.");
            }
        });
        mapper.applyUpdate(existing, request);
        return mapper.toResponse(repository.save(existing));
    }

    @Transactional
    public BookResponse patch(Long id, PatchBookRequest request) {
        BookEntity existing = findOrThrow(id);
        if (request.title() == null && request.category() == null
                && request.totalCopies() == null && request.availableCopies() == null) {
            throw new InvalidInputException("At least one field must be provided for PATCH.");
        }
        int nextTotal = request.totalCopies() != null ? request.totalCopies() : existing.getTotalCopies();
        int nextAvail = request.availableCopies() != null ? request.availableCopies() : existing.getAvailableCopies();
        if (nextAvail > nextTotal) {
            throw new InvalidInputException("availableCopies cannot exceed totalCopies.");
        }
        if (request.title() != null) {
            existing.setTitle(request.title().trim());
        }
        if (request.category() != null) {
            existing.setCategory(request.category().trim());
        }
        existing.setTotalCopies(nextTotal);
        existing.setAvailableCopies(nextAvail);
        existing.setUpdatedAt(Instant.now());
        return mapper.toResponse(repository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id=" + id);
        }
        repository.deleteById(id);
    }

    private BookEntity findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id=" + id));
    }
}
