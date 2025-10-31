package com.example.library.controller;

import com.example.library.dto.BorrowRequest;
import com.example.library.dto.ReturnRequest;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.Borrower;
import com.example.library.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class BorrowController {
    private final BorrowService borrowSvc;
    public BorrowController(BorrowService borrowSvc) { this.borrowSvc = borrowSvc; }

    @PostMapping("/borrow")
    public BorrowRecord borrow(@Valid @RequestBody BorrowRequest req) {
        return borrowSvc.borrow(req.borrowerId, req.bookId);
    }

    @PostMapping("/return")
    public BorrowRecord returnBook(@Valid @RequestBody ReturnRequest req) {
        return borrowSvc.returnBook(req.borrowerId, req.bookId);
    }

    @GetMapping("/records/active")
    public List<BorrowRecord> active() {
        return borrowSvc.getActiveRecords();
    }

    @GetMapping("/borrowers/{id}/records")
    public List<BorrowRecord> history(@PathVariable UUID id) {
        return borrowSvc.getBorrowerRecords(id);
    }

    @GetMapping("/borrowers/overdue")
    public List<BorrowRecord> overdue() {
        return borrowSvc.getOverdueRecords();
    }

    @PostMapping("/borrowers")
    public Borrower borrow(@Valid @RequestBody Borrower req) {
        return borrowSvc.addBorrower(req);
    }
}
