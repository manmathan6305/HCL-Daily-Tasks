package com.hcl.rest.books.service;

import com.hcl.rest.books.dto.AuthorResponse;
import com.hcl.rest.books.dto.BookResponse;
import com.hcl.rest.books.dto.BookV2Response;
import com.hcl.rest.books.dto.CreateBookRequest;
import com.hcl.rest.books.dto.PatchBookRequest;
import com.hcl.rest.books.dto.UpdateBookRequest;
import com.hcl.rest.books.mapper.BookMapper;
import com.hcl.rest.books.model.AuthorEntity;
import com.hcl.rest.books.model.BookEntity;
import com.hcl.rest.books.repository.InMemoryAuthorRepository;
import com.hcl.rest.books.repository.InMemoryBookRepository;
import com.hcl.rest.common.BusinessRuleViolationException;
import com.hcl.rest.common.DuplicateResourceException;
import com.hcl.rest.common.InvalidInputException;
import com.hcl.rest.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class BookService {

    private final InMemoryBookRepository bookRepository;
    private final InMemoryAuthorRepository authorRepository;
    private final BookMapper mapper;

    public BookService(
            InMemoryBookRepository bookRepository,
            InMemoryAuthorRepository authorRepository,
            BookMapper mapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.mapper = mapper;
    }

    public List<AuthorResponse> listAuthors() {
        return authorRepository.findAll().stream()
                .map(mapper::toAuthorResponse)
                .toList();
    }

    public AuthorResponse getAuthorById(Long authorId) {
        return mapper.toAuthorResponse(findAuthorOrThrow(authorId));
    }

    public List<BookResponse> getBooksByAuthor(Long authorId, Boolean available) {
        findAuthorOrThrow(authorId);
        return bookRepository.findByAuthorId(authorId).stream()
                .filter(book -> available == null || (book.getAvailableCopies() > 0) == available)
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse createBookForAuthor(Long authorId, CreateBookRequest request) {
        AuthorEntity author = findAuthorOrThrow(authorId);
        CreateBookRequest normalized = new CreateBookRequest(
                author.getId(),
                request.isbn(),
                request.title(),
                author.getName(),
                request.category(),
                request.totalCopies(),
                request.availableCopies()
        );
        return create(normalized);
    }

    public List<BookResponse> search(String title, String author, String category, Boolean available) {
        return bookRepository.findAll().stream()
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
        return mapper.toResponse(findBookOrThrow(id));
    }

    public BookV2Response getByIdV2(Long id) {
        BookEntity book = findBookOrThrow(id);
        AuthorEntity author = findAuthorOrThrow(book.getAuthorId());
        return mapper.toV2Response(book, author);
    }

    public BookResponse create(CreateBookRequest request) {
        Long authorId = request.authorId() != null ? request.authorId() : 1L;
        AuthorEntity author = authorRepository.findById(authorId).orElse(null);
        String resolvedAuthorName = !isBlank(request.author())
                ? request.author().trim()
                : (author != null ? author.getName() : null);

        validateRequiredFields(request.isbn(), request.title(), resolvedAuthorName,
                request.category(), request.totalCopies(), request.availableCopies());
        validateCopyInvariant(request.totalCopies(), request.availableCopies());

        bookRepository.findByIsbn(request.isbn().trim()).ifPresent(existing -> {
            throw new DuplicateResourceException("Book with ISBN " + request.isbn().trim() + " already exists.");
        });

        BookEntity saved = bookRepository.save(mapper.toEntity(authorId, resolvedAuthorName, request));
        return mapper.toResponse(saved);
    }

    public BookResponse update(Long id, UpdateBookRequest request) {
        BookEntity existing = findBookOrThrow(id);
        Long authorId = request.authorId() != null ? request.authorId() : existing.getAuthorId();
        String authorName = !isBlank(request.author()) ? request.author().trim() : existing.getAuthor();

        validateRequiredFields(request.isbn(), request.title(), authorName,
                request.category(), request.totalCopies(), request.availableCopies());
        validateCopyInvariant(request.totalCopies(), request.availableCopies());

        bookRepository.findByIsbn(request.isbn().trim()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new DuplicateResourceException("ISBN " + request.isbn().trim() + " belongs to another book.");
            }
        });

        mapper.applyFullUpdate(existing, authorId, authorName, request);
        return mapper.toResponse(bookRepository.save(existing));
    }

    public BookResponse patch(Long id, PatchBookRequest request) {
        BookEntity existing = findBookOrThrow(id);
        if (request.title() == null && request.category() == null
                && request.totalCopies() == null && request.availableCopies() == null) {
            throw new InvalidInputException("At least one field must be provided for PATCH.");
        }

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
        return mapper.toResponse(bookRepository.save(existing));
    }

    public void delete(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Book not found with id=" + id);
        }
    }

    private BookEntity findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id=" + id));
    }

    private AuthorEntity findAuthorOrThrow(Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id=" + authorId));
    }

    private void validateRequiredFields(
            String isbn, String title, String author, String category,
            Integer totalCopies, Integer availableCopies) {
        if (isBlank(isbn) || isBlank(title) || isBlank(author) || isBlank(category)) {
            throw new InvalidInputException("isbn, title, author, and category are required.");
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
