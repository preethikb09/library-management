package com.example.library.service;

import com.example.library.entity.*;
import com.example.library.exception.BadRequestException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BorrowService {
    private final BorrowRecordRepository recordRepo;
    private final BorrowerRepository borrowerRepo;
    private final BookRepository bookRepo;

    // default fine per day if no policy table
    private final double DEFAULT_FINE_PER_DAY = 1.0;

    public BorrowService(BorrowRecordRepository recordRepo, BorrowerRepository borrowerRepo, BookRepository bookRepo) {
        this.recordRepo = recordRepo;
        this.borrowerRepo = borrowerRepo;
        this.bookRepo = bookRepo;
    }

    @Transactional
    public BorrowRecord borrow(UUID borrowerId, UUID bookId) {
        var borrower = borrowerRepo.findById(borrowerId).orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));
        var book = bookRepo.findById(bookId).filter(b->!b.isDeleted()).orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        long activeCount = recordRepo.countByBorrowerIdAndActiveTrue(borrowerId);
        if (activeCount >= borrower.getMaxBorrowLimit()) throw new BadRequestException("Borrow limit exceeded");
        if (book.getAvailableCopies() <= 0) throw new BadRequestException("No available copies");

        // reduce copy
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setAvailable(book.getAvailableCopies() > 0);
        bookRepo.save(book);

        BorrowRecord rec = new BorrowRecord();
        rec.setBook(book);
        rec.setBorrower(borrower);
        rec.setBorrowDate(LocalDate.now());
        rec.setDueDate(LocalDate.now().plusDays(14));
        rec.setActive(true);
        return recordRepo.save(rec);
    }

    @Transactional
    public BorrowRecord returnBook(UUID borrowerId, UUID bookId) {
        var recOpt = recordRepo.findByBookIdAndBorrowerIdAndActiveTrue(bookId, borrowerId);
        var rec = recOpt.orElseThrow(() -> new BadRequestException("No active borrow record found for this book and borrower"));

        rec.setReturnDate(LocalDate.now());
        rec.setActive(false);

        long daysLate = 0;
        if (rec.getReturnDate().isAfter(rec.getDueDate())) {
            daysLate = ChronoUnit.DAYS.between(rec.getDueDate(), rec.getReturnDate());
            rec.setFineAmount(daysLate * DEFAULT_FINE_PER_DAY);
        } else {
            rec.setFineAmount(0.0);
        }

        // increase available copies
        var book = rec.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        book.setAvailable(book.getAvailableCopies() > 0);
        bookRepo.save(book);

        return recordRepo.save(rec);
    }

    public List<BorrowRecord> getActiveRecords() {
        return recordRepo.findByActiveTrue();
    }

    public List<BorrowRecord> getBorrowerRecords(UUID borrowerId) {
        borrowerRepo.findById(borrowerId).orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));
        return recordRepo.findByBorrowerId(borrowerId);
    }

    public List<BorrowRecord> getOverdueRecords() {
        return recordRepo.findOverdueRecords(LocalDate.now());
    }

    public Borrower addBorrower(Borrower borrower) {
        return borrowerRepo.save(borrower);
    }
}
