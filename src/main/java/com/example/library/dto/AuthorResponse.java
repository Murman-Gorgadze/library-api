package com.example.library.dto;

import com.example.library.entity.Author;

public record AuthorResponse(Long id, String name, String email, String country) {
    public static AuthorResponse from(Author a) {
        return new AuthorResponse(a.getId(), a.getName(), a.getEmail(), a.getCountry());
    }
}
