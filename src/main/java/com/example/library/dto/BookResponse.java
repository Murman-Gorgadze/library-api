package com.example.library.dto;

import com.example.library.entity.Book;
import com.example.library.entity.Category;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

public record BookResponse(Long id, String title, String isbn, Integer publishedYear, BigDecimal price,
                           String coverFileName, Long authorId, String authorName, Set<String> categories) {
    public static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getIsbn(), b.getPublishedYear(), b.getPrice(),
                b.getCoverFileName(), b.getAuthor().getId(), b.getAuthor().getName(),
                b.getCategories().stream().map(Category::getName).collect(Collectors.toSet()));
    }
}
