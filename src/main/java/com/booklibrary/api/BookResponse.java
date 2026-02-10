package com.booklibrary.api;

import java.util.UUID;

public record BookResponse(
        UUID id,
        String title,
        String author,
        int publicationYear
) {
}
