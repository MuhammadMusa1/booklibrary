package com.booklibrary.service;

import com.booklibrary.api.BookRequest;
import com.booklibrary.domain.Book;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BookService {

    private final Map<UUID, Book> storage = new ConcurrentHashMap<>();

    public List<Book> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Book::title))
                .toList();
    }

    public Book findById(UUID id) {
        Book book = storage.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    public Book create(BookRequest request) {
        UUID id = UUID.randomUUID();
        Book book = new Book(id, request.title(), request.author(), request.publicationYear());
        storage.put(id, book);
        return book;
    }

    public Book update(UUID id, BookRequest request) {
        if (!storage.containsKey(id)) {
            throw new BookNotFoundException(id);
        }
        Book updated = new Book(id, request.title(), request.author(), request.publicationYear());
        storage.put(id, updated);
        return updated;
    }

    public void delete(UUID id) {
        if (storage.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }
}
