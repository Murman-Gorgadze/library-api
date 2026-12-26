package com.example.library.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import com.example.library.dto.AuthorBookCount;
import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.dto.MessageResponse;
import com.example.library.i18n.Messages;
import com.example.library.service.AuthorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;
    private final Messages messages;

    @Operation(summary = "Get a paginated and sorted list of authors")
    @GetMapping
    public Page<AuthorResponse> list(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(defaultValue = "name") String sortBy,
                                     @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return authorService.findAll(pageable);
    }

    @Operation(summary = "Get an author by id")
    @GetMapping("/{id}")
    public AuthorResponse get(@PathVariable Long id) {
        return authorService.findById(id);
    }

    @Operation(summary = "Find an author by email")
    @GetMapping("/by-email")
    public AuthorResponse getByEmail(@RequestParam String email) {
        return authorService.findByEmail(email);
    }

    @Operation(summary = "Search authors by country and name")
    @GetMapping("/search")
    public List<AuthorResponse> search(@RequestParam String country,
                                       @RequestParam(defaultValue = "") String name) {
        return authorService.search(country, name);
    }

    @Operation(summary = "Get the number of books per author")
    @GetMapping("/stats/book-counts")
    public List<AuthorBookCount> bookCounts() {
        return authorService.bookCounts();
    }

    @Operation(summary = "Create a new author (requires authentication)")
    @PostMapping
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authorService.create(request));
    }

    @Operation(summary = "Update an existing author (requires authentication)")
    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
        return authorService.update(id, request);
    }

    @Operation(summary = "Delete an author by id (requires authentication)")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        authorService.delete(id);
        return new MessageResponse(HttpStatus.OK.value(), messages.get("success.author.deleted", id));
    }
}
