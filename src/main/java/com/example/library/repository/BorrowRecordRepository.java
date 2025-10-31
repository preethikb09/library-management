package com.example.library.repository;

import com.example.library.entity.BorrowRecord;
import com.example.library.entity.Borrower;
import com.example.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, UUID> {
    List<BorrowRecord> findByBorrowerId(java.util.UUID borrowerId);
    List<BorrowRecord> findByActiveTrue();
    Optional<BorrowRecord> findByBookIdAndBorrowerIdAndActiveTrue(UUID bookId, UUID borrowerId);
    @Query("select br from BorrowRecord br where br.dueDate < :today and br.returnDate is null")
    List<BorrowRecord> findOverdueRecords(LocalDate today);
    long countByBorrowerIdAndActiveTrue(UUID borrowerId);
}
