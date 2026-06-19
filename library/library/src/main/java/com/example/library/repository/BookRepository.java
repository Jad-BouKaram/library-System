package com.example.library.repository;


import com.example.library.Model.entity.Book;
import com.example.library.Model.enums.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByCategory(Category category);
    List<Book> findByAuthorId(Long authorId);
    boolean existsByIsbn(String isbn);
}
