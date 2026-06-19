package com.example.library.controller;

import com.example.library.Model.dto.request.AuthorRequest;
import com.example.library.Model.dto.response.AuthorResponse;
import com.example.library.Model.dto.response.BookResponse;
import com.example.library.services.AuthorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/authors")
@RequiredArgsConstructor
@Tag(name = "Authors", description = "Manage authors and their books")


public class AuthorController {

    private final AuthorService authorService;

    @PostMapping
    public ResponseEntity <AuthorResponse> create(@Valid @RequestBody AuthorRequest request){
        return ResponseEntity.ok(authorService.addAuthor(request));

    }
    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> viewAuthor(@PathVariable Long id) {
        return ResponseEntity.ok(authorService.viewAuthor(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity <AuthorResponse> update(@PathVariable Long id, @RequestBody AuthorRequest request){
        return ResponseEntity.ok(authorService.updateAuthor(id , request));
    }

    @GetMapping
    public ResponseEntity <List<AuthorResponse>> getAll(){
        return ResponseEntity.ok(authorService.viewAllAuthors());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        authorService.deleteAuthor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{authorId}/books")
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(@PathVariable Long authorId) {
        return ResponseEntity.ok(authorService.getBooksByAuthor(authorId));
    }
}
