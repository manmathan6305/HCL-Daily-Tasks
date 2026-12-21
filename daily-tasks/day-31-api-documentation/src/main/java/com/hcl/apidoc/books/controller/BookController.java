package com.hcl.apidoc.books.controller;

import com.hcl.apidoc.books.dto.BookGroupRequest;
import com.hcl.apidoc.books.dto.BookResponse;
import com.hcl.apidoc.books.dto.CreateBookRequest;
import com.hcl.apidoc.books.dto.PatchBookRequest;
import com.hcl.apidoc.books.dto.UpdateBookRequest;
import com.hcl.apidoc.books.service.BookService;
import com.hcl.apidoc.common.OpenApiExamples;
import com.hcl.apidoc.common.ValidationGroups.OnCreate;
import com.hcl.apidoc.common.ValidationGroups.OnUpdate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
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

@Tag(name = "Books", description = "School Library Books CRUD, filtering, and validation group endpoints")
@Validated
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(
            summary = "List or search books",
            description = "Returns all library books, optionally filtered by case-insensitive title substring or category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = BookResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid query filter length",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "InvalidTitleFilter", value = OpenApiExamples.PROBLEM_VALIDATION_BOOK)))
    })
    @GetMapping
    public ResponseEntity<List<BookResponse>> listBooks(
            @Parameter(description = "Optional case-insensitive title search substring (2-80 chars)", example = "Java")
            @RequestParam(required = false) @Size(min = 2, max = 80, message = "title filter must be 2-80 chars.") String title,
            @Parameter(description = "Optional exact category filter (2-40 chars)", example = "Spring")
            @RequestParam(required = false) @Size(min = 2, max = 40, message = "category filter must be 2-40 chars.") String category) {
        return ResponseEntity.ok(bookService.search(title, category));
    }

    @Operation(
            summary = "Get book by ID",
            description = "Fetches a single book by its positive numeric identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "400", description = "Path variable id is non-positive or non-numeric",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "InvalidPathId", value = OpenApiExamples.PROBLEM_VALIDATION_BOOK))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "BookNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_BOOK)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(
            @Parameter(description = "Positive numeric book ID", example = "1", required = true)
            @PathVariable @Positive(message = "id must be a positive number.") Long id) {
        return ResponseEntity.ok(bookService.getById(id));
    }

    @Operation(
            summary = "Register a new book",
            description = "Creates a new book after verifying ISBN-10/13 checksum (@ValidIsbn) and copy count consistency (@ValidCopyCounts).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created",
                    headers = @Header(name = "Location", description = "URI of the newly created book", schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed (invalid ISBN, copy count mismatch, or malformed JSON)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "ValidationError", value = OpenApiExamples.PROBLEM_VALIDATION_BOOK))),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN already exists",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "DuplicateIsbn", value = OpenApiExamples.PROBLEM_CONFLICT_BOOK)))
    })
    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Book payload to create",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateBookRequest.class),
                            examples = @ExampleObject(name = "EffectiveJava", value = """
                                    {
                                      "isbn": "978-0134685991",
                                      "title": "Effective Java",
                                      "author": "Joshua Bloch",
                                      "category": "Java",
                                      "totalCopies": 5,
                                      "availableCopies": 4,
                                      "publisherEmail": "books@addisonwesley.com",
                                      "nextAuditDate": "2028-05-01"
                                    }
                                    """)))
            @Valid @RequestBody CreateBookRequest request) {
        BookResponse created = bookService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(
            summary = "Replace an existing book",
            description = "Full PUT replacement of a book resource by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "ValidationError", value = OpenApiExamples.PROBLEM_VALIDATION_BOOK))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "BookNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_BOOK))),
            @ApiResponse(responseCode = "409", description = "ISBN belongs to another book",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "DuplicateIsbn", value = OpenApiExamples.PROBLEM_CONFLICT_BOOK)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @Parameter(description = "Positive numeric book ID", example = "1", required = true)
            @PathVariable @Positive(message = "id must be a positive number.") Long id,
            @Valid @RequestBody UpdateBookRequest request) {
        return ResponseEntity.ok(bookService.update(id, request));
    }

    @Operation(
            summary = "Partially update a book",
            description = "Updates one or more optional fields (title, category, totalCopies, availableCopies) while keeping remaining fields intact.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book patched",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "400", description = "Empty patch payload or availableCopies > totalCopies",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "InvalidPatch", value = OpenApiExamples.PROBLEM_VALIDATION_BOOK))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "BookNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_BOOK)))
    })
    @PatchMapping("/{id}")
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "Positive numeric book ID", example = "1", required = true)
            @PathVariable @Positive(message = "id must be a positive number.") Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Fields to partially update",
                    required = true,
                    content = @Content(schema = @Schema(implementation = PatchBookRequest.class),
                            examples = @ExampleObject(name = "UpdateAvailableCopies", value = """
                                    {
                                      "availableCopies": 2
                                    }
                                    """)))
            @Valid @RequestBody PatchBookRequest request) {
        return ResponseEntity.ok(bookService.patch(id, request));
    }

    @Operation(
            summary = "Delete a book",
            description = "Deletes a book by ID and returns 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid ID parameter",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "BookNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_BOOK)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Positive numeric book ID", example = "1", required = true)
            @PathVariable @Positive(message = "id must be a positive number.") Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Validate BookGroupRequest with OnCreate group",
            description = "Demonstrates Bean Validation group OnCreate where id must be omitted (null).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OnCreate group validation passed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookGroupRequest.class))),
            @ApiResponse(responseCode = "400", description = "OnCreate validation failed (e.g. id was supplied)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "OnCreateGroupError", value = OpenApiExamples.PROBLEM_VALIDATION_BOOK)))
    })
    @PostMapping("/groups")
    public ResponseEntity<BookGroupRequest> validateOnCreateGroup(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "BookGroupRequest without id",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BookGroupRequest.class),
                            examples = @ExampleObject(name = "CreateGroupPayload", value = """
                                    {
                                      "isbn": "978-0134685991",
                                      "title": "Effective Java"
                                    }
                                    """)))
            @Validated(OnCreate.class) @RequestBody BookGroupRequest request) {
        return ResponseEntity.ok(request);
    }

    @Operation(
            summary = "Validate BookGroupRequest with OnUpdate group",
            description = "Demonstrates Bean Validation group OnUpdate where positive id is required.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OnUpdate group validation passed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookGroupRequest.class))),
            @ApiResponse(responseCode = "400", description = "OnUpdate validation failed (e.g. id missing or non-positive)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "OnUpdateGroupError", value = OpenApiExamples.PROBLEM_VALIDATION_BOOK)))
    })
    @PutMapping("/groups")
    public ResponseEntity<BookGroupRequest> validateOnUpdateGroup(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "BookGroupRequest with positive id",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BookGroupRequest.class),
                            examples = @ExampleObject(name = "UpdateGroupPayload", value = """
                                    {
                                      "id": 1,
                                      "isbn": "978-0134685991",
                                      "title": "Effective Java"
                                    }
                                    """)))
            @Validated(OnUpdate.class) @RequestBody BookGroupRequest request) {
        return ResponseEntity.ok(request);
    }
}
