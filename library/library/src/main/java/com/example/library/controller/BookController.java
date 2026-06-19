package com.example.library.controller;

import com.example.library.Model.dto.request.BookRequest;
import com.example.library.Model.dto.response.BookResponse;
import com.example.library.Model.enums.Category;
import com.example.library.services.BookService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/book")
@RequiredArgsConstructor
@Tag(name = "Books", description = "Manage books")
public class BookController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<BookResponse> addBook(@Valid @RequestBody BookRequest request){
        return ResponseEntity.ok(bookService.addBook(request));
    }
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> viewBook(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.viewBook(id));
    }
    @PatchMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(@PathVariable Long id ,  BookRequest request){
        return ResponseEntity.ok(bookService.updateBook(id,request));
    }
    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks(){
        return ResponseEntity.ok(bookService.viewAllBooks());

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        bookService.deleteBook(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("search/title")
    public ResponseEntity<List<BookResponse>> findByTitle(@RequestParam String title){
        return ResponseEntity.ok(bookService.searchByTitle(title));
    }

    @GetMapping("search/category")
    public ResponseEntity<List<BookResponse>> findByCategory(@RequestParam Category category){
        return ResponseEntity.ok(bookService.searchByCategory(category));
    }
    @GetMapping("search/author")
    public ResponseEntity<List<BookResponse>> findByAuthor(@RequestParam Long authorId){
        return ResponseEntity.ok(bookService.searchByAuthor(authorId));
    }

}
