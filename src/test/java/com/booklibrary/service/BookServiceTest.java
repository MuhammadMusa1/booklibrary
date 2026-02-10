package com.booklibrary.service;

import com.booklibrary.api.BookRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookServiceTest {

    private final BookService service = new BookService();

    @Test
    void createAndFindByIdShouldWork() {
        BookRequest request = new BookRequest("Domain-Driven Design", "Eric Evans", 2003);

        var created = service.create(request);
        var found = service.findById(created.id());

        assertEquals("Domain-Driven Design", found.title());
        assertEquals("Eric Evans", found.author());
        assertEquals(2003, found.publicationYear());
    }

    @Test
    void findByIdShouldThrowWhenNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.findById(java.util.UUID.randomUUID()));
    }
}
