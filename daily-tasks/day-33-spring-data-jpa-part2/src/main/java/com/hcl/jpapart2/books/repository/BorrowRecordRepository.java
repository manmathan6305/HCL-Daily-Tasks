package com.hcl.jpapart2.books.repository;

import com.hcl.jpapart2.books.model.BorrowRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecordEntity, Long> {
    List<BorrowRecordEntity> findByBook_IdOrderByBorrowedAtDesc(Long bookId);
}
