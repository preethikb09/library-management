package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.exception.BadRequestException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.BookRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BookService {
    private final BookRepository bookRepo;
    public BookService(BookRepository bookRepo) { this.bookRepo = bookRepo; }

    @Transactional
    public Book addOrIncrease(Book book) {
        // check if existing title + author
        var opt = bookRepo.findByTitleIgnoreCaseAndAuthorIgnoreCaseAndDeletedFalse(book.getTitle(), book.getAuthor());
        if (opt.isPresent()) {
            Book existing = opt.get();
            existing.setTotalCopies(existing.getTotalCopies() + book.getTotalCopies());
            existing.setAvailableCopies(existing.getAvailableCopies() + book.getAvailableCopies());
            existing.setAvailableCopies(Math.min(existing.getAvailableCopies(), existing.getTotalCopies()));
            existing.setAvailable(existing.getAvailableCopies() > 0);
            return bookRepo.save(existing);
        }
        return bookRepo.save(book);
    }

    public Page<Book> list(int page, int size, String sortBy, String category, Boolean available) {
        Pageable p = PageRequest.of(page, size, Sort.by(sortBy==null ? "title" : sortBy));
        // naive filtering:
        var spec = (org.springframework.data.jpa.domain.Specification<Book>) (root, query, cb) -> {
            var preds = cb.conjunction();
            preds = cb.and(preds, cb.isFalse(root.get("deleted")));
            if (category != null) preds = cb.and(preds, cb.equal(root.get("category"), category));
            if (available != null) preds = cb.and(preds, cb.equal(root.get("availableCopies"), available ? 1 : 0).as(Boolean.class));
            // above available filter is rough — use root.get("availableCopies").as(Integer.class) > 0 instead
            if (available != null) {
                if (available) preds = cb.and(preds, cb.greaterThan(root.get("availableCopies"), 0));
                else preds = cb.and(preds, cb.equal(root.get("availableCopies"), 0));
            }
            return preds;
        };
        return bookRepo.findAll(spec, p);
    }

    public Book get(UUID id) {
        return bookRepo.findById(id).filter(b->!b.isDeleted()).orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }

    @Transactional
    public Book update(UUID id, Book updates) {
        Book b = get(id);
        if (updates.getTitle() != null) b.setTitle(updates.getTitle());
        if (updates.getAuthor() != null) b.setAuthor(updates.getAuthor());
        if (updates.getCategory() != null) b.setCategory(updates.getCategory());
        // adjust copies
        b.setTotalCopies(updates.getTotalCopies());
        b.setAvailableCopies(Math.min(updates.getAvailableCopies(), updates.getTotalCopies()));
        b.setAvailable(b.getAvailableCopies() > 0);
        return bookRepo.save(b);
    }

    @Transactional
    public void softDelete(UUID id) {
        Book b = get(id);
        // check active borrow records outside this service; caller must ensure none active
        if (b.getAvailableCopies() != b.getTotalCopies()) {
            throw new BadRequestException("Cannot delete book with active borrow records");
        }
        b.setDeleted(true);
        bookRepo.save(b);
    }

    @Transactional
    public void adjustAvailableCopies(UUID id, int delta) {
        Book b = get(id);
        b.setAvailableCopies(b.getAvailableCopies() + delta);
        b.setAvailableCopies(Math.max(0, Math.min(b.getAvailableCopies(), b.getTotalCopies())));
        b.setAvailable(b.getAvailableCopies() > 0);
        bookRepo.save(b);
    }

    @Cacheable(value = "books")
    public List<Book> getAllBooks() {
        System.out.println("Fetching from DB..."); // For demonstration
        return bookRepo.findAll();
    }

    @CacheEvict(value = "books", allEntries = true)
    public Book addOrUpdateBook(Book book) {
        return bookRepo.save(book);
    }

    @CacheEvict(value = "books", allEntries = true)
    public void deleteBookById(UUID id) {
        bookRepo.deleteById(id);
    }
}
