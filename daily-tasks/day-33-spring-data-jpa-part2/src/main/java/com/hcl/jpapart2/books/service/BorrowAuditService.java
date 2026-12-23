package com.hcl.jpapart2.books.service;

import com.hcl.jpapart2.books.model.BorrowAuditLogEntity;
import com.hcl.jpapart2.books.repository.BorrowAuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Demonstrates Propagation.REQUIRES_NEW: audit log commits independently even if the outer
 * borrow transaction rolls back.
 */
@Service
public class BorrowAuditService {

    private final BorrowAuditLogRepository auditRepository;

    public BorrowAuditService(BorrowAuditLogRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAudit(Long bookId, String borrower, String outcome, String message) {
        auditRepository.save(new BorrowAuditLogEntity(bookId, borrower, outcome, message, Instant.now()));
    }
}
