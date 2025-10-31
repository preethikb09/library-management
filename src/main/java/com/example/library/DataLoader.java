package com.example.library;

import com.example.library.entity.*;
import com.example.library.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final BookRepository bookRepo;
    private final BorrowerRepository borrowerRepo;

    public DataLoader(BookRepository bookRepo, BorrowerRepository borrowerRepo) {
        this.bookRepo = bookRepo;
        this.borrowerRepo = borrowerRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        Book b1 = new Book();
        b1.setTitle("Effective Java");
        b1.setAuthor("Joshua Bloch");
        b1.setCategory("Tech");
        b1.setTotalCopies(3);
        b1.setAvailableCopies(3);
        bookRepo.save(b1);

        Book b2 = new Book();
        b2.setTitle("Clean Code");
        b2.setAuthor("Robert C. Martin");
        b2.setCategory("Tech");
        b2.setTotalCopies(2);
        b2.setAvailableCopies(2);
        bookRepo.save(b2);

        Borrower p = new Borrower();
        p.setName("Alice");
        p.setEmail("alice@example.com");
        p.setMembershipType(MembershipType.BASIC);
        p.setMaxBorrowLimit(2);
        borrowerRepo.save(p);

        Borrower q = new Borrower();
        q.setName("Bob");
        q.setEmail("bob@example.com");
        q.setMembershipType(MembershipType.PREMIUM);
        q.setMaxBorrowLimit(5);
        borrowerRepo.save(q);
    }
}
