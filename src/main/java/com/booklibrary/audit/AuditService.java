package com.booklibrary.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuditService {

    /** Dedicated logger so audit lines can be routed to a separate appender / SIEM. */
    private static final Logger AUDIT_LOG = LoggerFactory.getLogger("AUDIT");

    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    /**
     * Stores the audit record in the caller's transaction, so the change and its audit
     * record are committed or rolled back together.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(AuditEvent.Action action, String entityType, String entityId, String details) {
        Instant now = Instant.now();
        String principal = CurrentPrincipal.name();
        repository.save(new AuditEvent(now, principal, action, entityType, entityId, details));
        AUDIT_LOG.info("action={} entityType={} entityId={} principal={}", action, entityType, entityId, principal);
    }
}
