package com.booklibrary.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.Year;
import java.util.UUID;

public record Book(
        UUID id,
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Author is required") String author,
        @Positive(message = "Publication year must be positive") int publicationYear
) {
    public Book {
        if (publicationYear > Year.now().getValue()) {
            throw new IllegalArgumentException("Publication year cannot be in the future");
        }
    }
}
