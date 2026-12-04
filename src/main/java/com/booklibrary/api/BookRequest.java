package com.booklibrary.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must be at most 255 characters") String title,
        @NotBlank(message = "Author is required")
        @Size(max = 255, message = "Author must be at most 255 characters") String author,
        // Integer, not int: a missing value must be reported as missing, not silently become 0.
        @NotNull(message = "Publication year is required")
        @Positive(message = "Publication year must be positive") Integer publicationYear
) {
}
