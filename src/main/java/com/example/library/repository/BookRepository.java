package com.example.library.repository;

import com.example.library.entity.Book;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID>, JpaSpecificationExecutor<Book> {
    Optional<Book> findByTitleIgnoreCaseAndAuthorIgnoreCaseAndDeletedFalse(String title, String author);
    List<Book> findByCategoryAndDeletedFalse(String category);
}
