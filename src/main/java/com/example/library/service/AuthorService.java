package com.example.library.service;

import lombok.RequiredArgsConstructor;
import com.example.library.dto.AuthorBookCount;
import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.entity.Author;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.AuthorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    @Transactional(readOnly = true)
    public Page<AuthorResponse> findAll(Pageable pageable) {
        return authorRepository.findAll(pageable).map(AuthorResponse::from);
    }

    @Transactional(readOnly = true)
    public AuthorResponse findById(Long id) {
        return AuthorResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public AuthorResponse findByEmail(String email) {
        return authorRepository.findByEmailIgnoreCase(email).map(AuthorResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with email " + email));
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
            throw new IllegalArgumentException("Email already in use: " + request.email());
        }
        Author author = new Author();
        apply(author, request);
        return AuthorResponse.from(authorRepository.save(author));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = getEntity(id);
        apply(author, request);
        return AuthorResponse.from(author);
    }

    @Transactional
    public void delete(Long id) {
        authorRepository.delete(getEntity(id));
    }

    Author getEntity(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id " + id));
    }

    private void apply(Author author, AuthorRequest request) {
        author.setName(request.name());
        author.setEmail(request.email());
        author.setCountry(request.country());
    }
}
