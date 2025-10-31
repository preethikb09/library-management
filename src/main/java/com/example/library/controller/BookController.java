package com.example.library.controller;

import com.example.library.entity.Book;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookSvc;
    public BookController(BookService bookSvc) { this.bookSvc = bookSvc; }

    @PostMapping
    public Book create(@Valid @RequestBody Book book) {
        return bookSvc.addOrIncrease(book);
    }

    @GetMapping
    public Page<Book> list(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String sortBy,
                           @RequestParam(required = false) String category,
                           @RequestParam(required = false) Boolean available) {
        return bookSvc.list(page, size, sortBy, category, available);
    }

    @PutMapping("/{id}")
    public Book update(@PathVariable UUID id, @RequestBody Book updates) {
        return bookSvc.update(id, updates);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        bookSvc.softDelete(id);
    }
}
