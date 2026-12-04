package com.booklibrary.service;

import com.booklibrary.api.BookRequest;
import com.booklibrary.audit.AuditEvent;
import com.booklibrary.audit.AuditEventRepository;
import com.booklibrary.domain.Book;
import com.booklibrary.domain.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class BookServiceTest {

    @Autowired
    private BookService service;

    @Autowired
    private AuditEventRepository auditEvents;

    @Autowired
    private BookRepository repository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void staleUpdateShouldFailInsteadOfOverwriting() {
        Book created = service.create(new BookRequest("Original", "Author", 2000));
        TransactionTemplate outer = new TransactionTemplate(transactionManager);
        TransactionTemplate inner = new TransactionTemplate(transactionManager);
        inner.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        assertThrows(OptimisticLockingFailureException.class, () -> outer.executeWithoutResult(status -> {
            Book stale = repository.findById(created.getId()).orElseThrow();
            // Another request changes the same book and commits first.
            inner.executeWithoutResult(s -> service.update(created.getId(), new BookRequest("Winner", "Author", 2000)));
            stale.update("Loser", "Author", 2000);
        }));

        assertEquals("Winner", service.findById(created.getId()).getTitle());
    }

    @Test
    @WithMockUser(username = "alice", roles = "LIBRARIAN")
    void createAndFindByIdShouldWork() {
        Book created = service.create(new BookRequest("Domain-Driven Design", "Eric Evans", 2003));
        Book found = service.findById(created.getId());

        assertEquals("Domain-Driven Design", found.getTitle());
        assertEquals("Eric Evans", found.getAuthor());
        assertEquals(2003, found.getPublicationYear());
        assertEquals("alice", found.getCreatedBy());
    }

    @Test
    void findByIdShouldThrowWhenNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.findById(UUID.randomUUID()));
    }

    @Test
    void futurePublicationYearShouldBeRejected() {
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequest("Future", "Nobody", 9999)));
    }

    @Test
    void updateAfterDeleteShouldNotResurrectBook() {
        Book created = service.create(new BookRequest("Gone", "Someone", 2000));
        service.delete(created.getId());

        assertThrows(BookNotFoundException.class,
                () -> service.update(created.getId(), new BookRequest("Back", "Someone", 2000)));
        assertThrows(BookNotFoundException.class, () -> service.findById(created.getId()));
    }

    @Test
    @WithMockUser(username = "bob", roles = "LIBRARIAN")
    void changesShouldBeAudited() {
        Book created = service.create(new BookRequest("Audited", "Author", 2010));
        service.update(created.getId(), new BookRequest("Audited 2", "Author", 2011));
        service.delete(created.getId());

        List<AuditEvent> events = auditEvents
                .findByEntityTypeAndEntityIdOrderByIdAsc("Book", created.getId().toString());

        assertEquals(List.of(AuditEvent.Action.CREATE, AuditEvent.Action.UPDATE, AuditEvent.Action.DELETE),
                events.stream().map(AuditEvent::getAction).toList());
        assertTrue(events.stream().allMatch(e -> e.getPrincipal().equals("bob")));
    }

    @Test
    void titlesShouldBeSortedIgnoringCase() {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        service.create(new BookRequest("zen " + marker, "Author", 2000));
        service.create(new BookRequest("Zebra " + marker, "Author", 2000));
        service.create(new BookRequest("apple " + marker, "Author", 2000));

        List<String> titles = service.findAll(0, BookService.MAX_PAGE_SIZE).getContent().stream()
                .map(Book::getTitle)
                .filter(title -> title.endsWith(marker))
                .toList();

        assertEquals(List.of("apple " + marker, "Zebra " + marker, "zen " + marker), titles);
    }

    @Test
    void pageSizeShouldBeCapped() {
        assertEquals(BookService.MAX_PAGE_SIZE, service.findAll(0, 10_000).getSize());
        assertEquals(1, service.findAll(-5, 0).getSize());
    }
}
