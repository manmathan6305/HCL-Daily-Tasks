package com.hcl.jpapart2.books.service;

import com.hcl.jpapart2.books.dto.AuthorWithBooksResponse;
import com.hcl.jpapart2.books.dto.BookResponse;
import com.hcl.jpapart2.books.dto.BorrowBookRequest;
import com.hcl.jpapart2.books.dto.BorrowResponse;
import com.hcl.jpapart2.books.dto.CreateBookRequest;
import com.hcl.jpapart2.books.dto.UpdateBookTitleRequest;
import com.hcl.jpapart2.books.model.AuthorEntity;
import com.hcl.jpapart2.books.model.BookEntity;
import com.hcl.jpapart2.books.model.BorrowRecordEntity;
import com.hcl.jpapart2.books.model.CategoryEntity;
import com.hcl.jpapart2.books.repository.AuthorRepository;
import com.hcl.jpapart2.books.repository.BookRepository;
import com.hcl.jpapart2.books.repository.BorrowRecordRepository;
import com.hcl.jpapart2.books.repository.CategoryRepository;
import com.hcl.jpapart2.common.BusinessRuleViolationException;
import com.hcl.jpapart2.common.DuplicateResourceException;
import com.hcl.jpapart2.common.InvalidInputException;
import com.hcl.jpapart2.common.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final BorrowAuditService auditService;
    private final EntityManager entityManager;

    public BookService(
            BookRepository bookRepository,
            AuthorRepository authorRepository,
            CategoryRepository categoryRepository,
            BorrowRecordRepository borrowRecordRepository,
            BorrowAuditService auditService,
            EntityManager entityManager) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.auditService = auditService;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> listPaged(String authorName, Pageable pageable) {
        String filter = (authorName == null || authorName.isBlank()) ? null : authorName.trim();
        return bookRepository.findAllPagedWithAuthor(filter, pageable)
                .map(b -> new BookResponse(
                        b.getId(),
                        b.getAuthor().getId(),
                        b.getAuthor().getName(),
                        b.getIsbn(),
                        b.getTitle(),
                        b.getTotalCopies(),
                        b.getAvailableCopies(),
                        b.getVersion(),
                        List.of()
                ));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> listAllWithDetailsFetchJoin() {
        return bookRepository.findAllWithAuthorAndCategories().stream()
                .map(this::toDetailedResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        BookEntity book = bookRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id=" + id));
        return toDetailedResponse(book);
    }

    @Transactional(readOnly = true)
    public AuthorWithBooksResponse getAuthorWithBooks(Long authorId) {
        AuthorEntity author = authorRepository.findByIdWithBooks(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id=" + authorId));
        List<BookResponse> books = author.getBooks().stream()
                .map(b -> new BookResponse(
                        b.getId(), author.getId(), author.getName(),
                        b.getIsbn(), b.getTitle(), b.getTotalCopies(), b.getAvailableCopies(),
                        b.getVersion(), List.of()))
                .toList();
        return new AuthorWithBooksResponse(author.getId(), author.getName(), author.getCountry(), author.getEmail(), books);
    }

    @Transactional
    public BookResponse create(CreateBookRequest request) {
        if (request.availableCopies() > request.totalCopies()) {
            throw new InvalidInputException("availableCopies cannot exceed totalCopies.");
        }
        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbn(isbn)) {
            throw new DuplicateResourceException("ISBN already exists: " + isbn);
        }
        AuthorEntity author = authorRepository.findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id=" + request.authorId()));

        BookEntity book = new BookEntity(author, isbn, request.title().trim(), request.totalCopies(), request.availableCopies());
        if (request.categories() != null) {
            for (String catName : request.categories()) {
                if (catName != null && !catName.isBlank()) {
                    CategoryEntity cat = categoryRepository.findByNameIgnoreCase(catName.trim())
                            .orElseGet(() -> categoryRepository.save(new CategoryEntity(catName.trim())));
                    book.getCategories().add(cat);
                }
            }
        }
        author.addBook(book);
        BookEntity saved = bookRepository.saveAndFlush(book);
        return toDetailedResponse(saved);
    }

    /**
     * Updates a book while checking optimistic lock @Version to surface stale concurrent edits as 409 Conflict.
     */
    @Transactional
    public BookResponse updateWithOptimisticLock(Long id, UpdateBookTitleRequest request) {
        if (request.availableCopies() > request.totalCopies()) {
            throw new InvalidInputException("availableCopies cannot exceed totalCopies.");
        }
        BookEntity current = bookRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id=" + id));

        // Detach and set client's expected version so Hibernate @Version check detects stale updates
        entityManager.detach(current);
        current.setTitle(request.title().trim());
        current.setTotalCopies(request.totalCopies());
        current.setAvailableCopies(request.availableCopies());
        current.setVersion(request.expectedVersion());

        try {
            BookEntity merged = bookRepository.saveAndFlush(current);
            return toDetailedResponse(merged);
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw ex;
        }
    }

    /**
     * Transactional borrow: decrements availableCopies and inserts BorrowRecordEntity atomically.
     * When simulateFailureAfterSave=true, a RuntimeException triggers rollback of BOTH writes,
     * while BorrowAuditService (Propagation.REQUIRES_NEW) records the failed attempt independently.
     */
    @Transactional
    public BorrowResponse borrowBook(Long bookId, BorrowBookRequest request) {
        BookEntity book = bookRepository.findWithDetailsById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id=" + bookId));
        if (book.getAvailableCopies() <= 0) {
            auditService.recordAudit(bookId, request.borrowerName().trim(), "REJECTED", "No available copies left.");
            throw new BusinessRuleViolationException("No available copies remaining for book id=" + bookId);
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(book);

        BorrowRecordEntity record = borrowRecordRepository.saveAndFlush(new BorrowRecordEntity(
                book,
                request.borrowerName().trim(),
                "BORROWED",
                Instant.now()
        ));

        if (request.simulateFailureAfterSave()) {
            auditService.recordAudit(bookId, request.borrowerName().trim(), "ROLLED_BACK",
                    "Simulated downstream failure after book decrement & borrow insert.");
            throw new BusinessRuleViolationException("Simulated downstream failure; borrow transaction rolled back.");
        }

        auditService.recordAudit(bookId, request.borrowerName().trim(), "COMMITTED",
                "Borrowed copy; remaining=" + book.getAvailableCopies());

        return new BorrowResponse(
                record.getId(),
                book.getId(),
                book.getTitle(),
                record.getBorrowerName(),
                book.getAvailableCopies(),
                record.getStatus(),
                record.getBorrowedAt()
        );
    }

    private BookResponse toDetailedResponse(BookEntity b) {
        List<String> cats = b.getCategories().stream()
                .map(CategoryEntity::getName)
                .sorted()
                .toList();
        return new BookResponse(
                b.getId(),
                b.getAuthor().getId(),
                b.getAuthor().getName(),
                b.getIsbn(),
                b.getTitle(),
                b.getTotalCopies(),
                b.getAvailableCopies(),
                b.getVersion(),
                cats
        );
    }
}
