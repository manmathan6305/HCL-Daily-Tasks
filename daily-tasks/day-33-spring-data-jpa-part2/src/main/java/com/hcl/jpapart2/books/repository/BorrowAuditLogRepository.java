package com.hcl.jpapart2.books.repository;

import com.hcl.jpapart2.books.model.BorrowAuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowAuditLogRepository extends JpaRepository<BorrowAuditLogEntity, Long> {
    List<BorrowAuditLogEntity> findByBookIdOrderByLoggedAtDesc(Long bookId);
}
