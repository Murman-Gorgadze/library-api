package com.example.library.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

public record BookRequest(
        @NotBlank @Size(max = 200, message = "{validation.size.max}") String title,
        @NotBlank @Size(min = 10, max = 17) String isbn,
        @NotNull @Min(1450) @Max(2100) Integer publishedYear,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotNull Long authorId,
        Set<Long> categoryIds) {
}
