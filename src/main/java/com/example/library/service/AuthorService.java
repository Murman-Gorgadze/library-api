package com.example.library.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.example.library.dto.AuthorBookCount;
import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.entity.Author;
import com.example.library.exception.BadRequestException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.AuthorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    @Transactional(readOnly = true)
    public Page<AuthorResponse> findAll(Pageable pageable) {
        log.debug("Listing authors: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return authorRepository.findAll(pageable).map(AuthorResponse::from);
    }

    @Transactional(readOnly = true)
    public AuthorResponse findById(Long id) {
        log.debug("Reading author id={}", id);
        return AuthorResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public AuthorResponse findByEmail(String email) {
        return authorRepository.findByEmailIgnoreCase(email).map(AuthorResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("error.author.not-found-by-email", email));
    }

    @Transactional(readOnly = true)
    public List<AuthorResponse> search(String country, String name) {
        return authorRepository.findByCountryAndNameContainingIgnoreCase(country, name)
                .stream().map(AuthorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AuthorBookCount> bookCounts() {
        return authorRepository.countBooksPerAuthor();
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        if (authorRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("error.author.email-exists", request.email());
        }
        Author author = new Author();
        apply(author, request);
        authorRepository.save(author);
        log.info("Author created: id={}", author.getId());
        return AuthorResponse.from(author);
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = getEntity(id);
        apply(author, request);
        authorRepository.flush(); // constraint violations must surface before success is logged
        log.info("Author updated: id={}", id);
        return AuthorResponse.from(author);
    }

    @Transactional
    public void delete(Long id) {
        authorRepository.delete(getEntity(id));
        authorRepository.flush();
        log.info("Author deleted: id={}", id);
    }

    Author getEntity(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.author.not-found", id));
    }

    private void apply(Author author, AuthorRequest request) {
        author.setName(request.name());
        author.setEmail(request.email());
        author.setCountry(request.country());
    }
}
