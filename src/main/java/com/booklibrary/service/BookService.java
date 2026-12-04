package com.booklibrary.service;

import com.booklibrary.api.BookRequest;
import com.booklibrary.audit.AuditEvent;
import com.booklibrary.audit.AuditService;
import com.booklibrary.domain.Book;
import com.booklibrary.domain.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BookService {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    private static final String ENTITY_TYPE = "Book";
    // Case-insensitive by title, then by id so pages are stable when titles repeat.
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("title").ignoreCase(), Sort.Order.asc("id"));

    private final BookRepository repository;
    private final AuditService auditService;

    public BookService(BookRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    public Page<Book> findAll(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return repository.findAll(PageRequest.of(safePage, safeSize, DEFAULT_SORT));
    }

    public Book findById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    @Transactional
    public Book create(BookRequest request) {
        validatePublicationYear(request.publicationYear());
        Book book = repository.save(new Book(request.title(), request.author(), request.publicationYear()));
        auditService.record(AuditEvent.Action.CREATE, ENTITY_TYPE, book.getId().toString(), describe(book));
        return book;
    }

    /**
     * Loads, changes and commits in one transaction. The @Version column makes a concurrent
     * update or delete fail with an optimistic-lock error instead of resurrecting the row.
     */
    @Transactional
    public Book update(UUID id, BookRequest request) {
        validatePublicationYear(request.publicationYear());
        Book book = findById(id);
        book.update(request.title(), request.author(), request.publicationYear());
        auditService.record(AuditEvent.Action.UPDATE, ENTITY_TYPE, id.toString(), describe(book));
        return book;
    }

    @Transactional
    public void delete(UUID id) {
        Book book = findById(id);
        repository.delete(book);
        auditService.record(AuditEvent.Action.DELETE, ENTITY_TYPE, id.toString(), describe(book));
    }

    private static void validatePublicationYear(int publicationYear) {
        if (publicationYear > Year.now().getValue()) {
            throw new InvalidBookException("Publication year cannot be in the future");
        }
    }

    private static String describe(Book book) {
        String details = "title=" + book.getTitle() + "; author=" + book.getAuthor()
                + "; publicationYear=" + book.getPublicationYear();
        return details.length() > 1000 ? details.substring(0, 1000) : details;
    }
}
