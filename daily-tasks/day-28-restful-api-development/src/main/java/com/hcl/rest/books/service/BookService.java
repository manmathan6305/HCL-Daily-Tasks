package com.hcl.rest.books.service;

import com.hcl.rest.books.dto.BookResponse;
import com.hcl.rest.books.dto.CreateBookRequest;
import com.hcl.rest.books.dto.PatchBookRequest;
import com.hcl.rest.books.dto.UpdateBookRequest;
import com.hcl.rest.books.mapper.BookMapper;
import com.hcl.rest.books.model.BookEntity;
import com.hcl.rest.books.repository.InMemoryBookRepository;
import com.hcl.rest.common.BusinessRuleViolationException;
import com.hcl.rest.common.DuplicateResourceException;
import com.hcl.rest.common.InvalidInputException;
import com.hcl.rest.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * In-memory business service for the Books API.
 */
@Service
public class BookService {

    private final InMemoryBookRepository repository;
    private final BookMapper mapper;

    public BookService(InMemoryBookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<BookResponse> search(String title, String author, String category, Boolean available) {
        return repository.findAll().stream()
                .filter(book -> title == null || title.isBlank()
                        || book.getTitle().toLowerCase().contains(title.trim().toLowerCase()))
                .filter(book -> author == null || author.isBlank()
                        || book.getAuthor().toLowerCase().contains(author.trim().toLowerCase()))
                .filter(book -> category == null || category.isBlank()
                        || book.getCategory().equalsIgnoreCase(category.trim()))
                .filter(book -> available == null || (book.getAvailableCopies() > 0) == available)
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse getById(Long id) {
        BookEntity entity = findEntityOrThrow(id);
        return mapper.toResponse(entity);
    }

    public BookResponse create(CreateBookRequest request) {
        validateRequiredFields(request.isbn(), request.title(), request.author(),
                request.category(), request.totalCopies(), request.availableCopies());
        validateCopyInvariant(request.totalCopies(), request.availableCopies());

        repository.findByIsbn(request.isbn().trim()).ifPresent(existing -> {
            throw new DuplicateResourceException("Book with ISBN " + request.isbn().trim() + " already exists.");
        });

        BookEntity saved = repository.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    public BookResponse update(Long id, UpdateBookRequest request) {
        BookEntity existing = findEntityOrThrow(id);
        validateRequiredFields(request.isbn(), request.title(), request.author(),
                request.category(), request.totalCopies(), request.availableCopies());
        validateCopyInvariant(request.totalCopies(), request.availableCopies());

        repository.findByIsbn(request.isbn().trim()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new DuplicateResourceException("ISBN " + request.isbn().trim() + " belongs to another book.");
            }
        });

        mapper.applyFullUpdate(existing, request);
        return mapper.toResponse(repository.save(existing));
    }

    public BookResponse patch(Long id, PatchBookRequest request) {
        BookEntity existing = findEntityOrThrow(id);
        String nextTitle = request.title() != null ? request.title().trim() : existing.getTitle();
        String nextCategory = request.category() != null ? request.category().trim() : existing.getCategory();
        int nextTotal = request.totalCopies() != null ? request.totalCopies() : existing.getTotalCopies();
        int nextAvailable = request.availableCopies() != null
                ? request.availableCopies()
                : existing.getAvailableCopies();

        if (nextTitle.isBlank() || nextCategory.isBlank()) {
            throw new InvalidInputException("Title and category cannot be blank.");
        }
        validateCopyInvariant(nextTotal, nextAvailable);

        existing.setTitle(nextTitle);
        existing.setCategory(nextCategory);
        existing.setTotalCopies(nextTotal);
        existing.setAvailableCopies(nextAvailable);
        existing.setUpdatedAt(Instant.now());
        return mapper.toResponse(repository.save(existing));
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new ResourceNotFoundException("Book not found with id=" + id);
        }
    }

    private BookEntity findEntityOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id=" + id));
    }

    private void validateRequiredFields(
            String isbn, String title, String author, String category,
            Integer totalCopies, Integer availableCopies) {
        if (isBlank(isbn) || isBlank(title) || isBlank(author) || isBlank(category)) {
            throw new InvalidInputException("isbn, title, author, and category are all required.");
        }
        if (totalCopies == null || availableCopies == null) {
            throw new InvalidInputException("totalCopies and availableCopies are required.");
        }
    }

    private void validateCopyInvariant(int totalCopies, int availableCopies) {
        if (totalCopies < 1 || availableCopies < 0) {
            throw new BusinessRuleViolationException("totalCopies must be >= 1 and availableCopies >= 0.");
        }
        if (availableCopies > totalCopies) {
            throw new BusinessRuleViolationException("availableCopies cannot exceed totalCopies.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
