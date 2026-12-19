package com.hcl.validation.books.service;

import com.hcl.validation.books.dto.BookResponse;
import com.hcl.validation.books.dto.CreateBookRequest;
import com.hcl.validation.books.dto.PatchBookRequest;
import com.hcl.validation.books.dto.UpdateBookRequest;
import com.hcl.validation.books.mapper.BookMapper;
import com.hcl.validation.books.model.BookEntity;
import com.hcl.validation.books.repository.InMemoryBookRepository;
import com.hcl.validation.common.DuplicateResourceException;
import com.hcl.validation.common.InvalidInputException;
import com.hcl.validation.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class BookService {

    private final InMemoryBookRepository repository;
    private final BookMapper mapper;

    public BookService(InMemoryBookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<BookResponse> search(String title, String category) {
        return repository.findAll().stream()
                .filter(b -> title == null || title.isBlank()
                        || b.getTitle().toLowerCase().contains(title.trim().toLowerCase()))
                .filter(b -> category == null || category.isBlank()
                        || b.getCategory().equalsIgnoreCase(category.trim()))
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    public BookResponse create(CreateBookRequest request) {
        repository.findByIsbn(request.isbn()).ifPresent(existing -> {
            throw new DuplicateResourceException("ISBN already exists: " + request.isbn());
        });
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    public BookResponse update(Long id, UpdateBookRequest request) {
        BookEntity existing = findOrThrow(id);
        repository.findByIsbn(request.isbn()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new DuplicateResourceException("ISBN already belongs to another book.");
            }
        });
        mapper.applyUpdate(existing, request);
        return mapper.toResponse(repository.save(existing));
    }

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

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new ResourceNotFoundException("Book not found with id=" + id);
        }
    }

    private BookEntity findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id=" + id));
    }
}
