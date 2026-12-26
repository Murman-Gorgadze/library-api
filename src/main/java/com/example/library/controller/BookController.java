package com.example.library.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import com.example.library.dto.BookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.dto.MessageResponse;
import com.example.library.i18n.Messages;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final Messages messages;

    /**
     * Paginated + sorted list, optionally filtered by title or category.
     * Example: /api/books?page=0&size=5&sortBy=price&direction=desc&category=Fantasy
     */
    @Operation(summary = "Get a paginated, sorted list of books, optionally filtered by title or category")
    @GetMapping
    public Page<BookResponse> list(@RequestParam(required = false) String title,
                                   @RequestParam(required = false) String category,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(defaultValue = "title") String sortBy,
                                   @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return bookService.findAll(title, category, pageable);
    }

    @Operation(summary = "Get a book by id")
    @GetMapping("/{id}")
    public BookResponse get(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @Operation(summary = "Get books of an author published since a given year")
    @GetMapping("/author/{authorId}")
    public List<BookResponse> byAuthorSince(@PathVariable Long authorId,
                                            @RequestParam(defaultValue = "0") Integer since) {
        return bookService.findByAuthorSince(authorId, since);
    }

    @Operation(summary = "Get books within a price range published since a given year")
    @GetMapping("/price-range")
    public List<BookResponse> priceRange(@RequestParam BigDecimal min,
                                         @RequestParam BigDecimal max,
                                         @RequestParam(defaultValue = "0") Integer since) {
        return bookService.findInPriceRange(min, max, since);
    }

    @Operation(summary = "Create a new book (requires authentication)")
    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(request));
    }

    @Operation(summary = "Update an existing book (requires authentication)")
    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request);
    }

    /** Upload a cover image (multipart/form-data, field name "file"). */
    @Operation(summary = "Upload a cover image for a book (requires authentication)")
    @PostMapping(value = "/{id}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BookResponse uploadCover(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return bookService.uploadCover(id, file);
    }

    @Operation(summary = "Delete a book by id (requires authentication)")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        bookService.delete(id);
        return new MessageResponse(HttpStatus.OK.value(), messages.get("success.book.deleted", id));
    }
}
