package com.example.library.services;


import com.example.library.Model.dto.request.AuthorRequest;
import com.example.library.Model.dto.response.AuthorResponse;
import com.example.library.Model.dto.response.BookResponse;
import com.example.library.Model.entity.Author;
import com.example.library.Model.entity.Book;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor

public class AuthorService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public AuthorResponse toResponse (Author author){
        return new AuthorResponse(
                author.getId(),
                author.getAuthorName(),
                author.getBiography()
        );
    }

    public AuthorResponse updateAuthor(Long id, AuthorRequest request){
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException( "Author not found with id: " +
                id));

        if (request.getName() != null) {
            author.setAuthorName(request.getName());
        }
        if (request.getBiography() != null) {
            author.setBiography(request.getBiography());
        }

            return toResponse(authorRepository.save(author));

    }

    public AuthorResponse addAuthor (AuthorRequest request){

        Author author = new Author(null,request.getName(),request.getBiography());

        return toResponse(authorRepository.save(author));

    }

    public AuthorResponse viewAuthor (Long id){

        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException( "Author not found with id: " +
                id));

        return(toResponse(author));
    }

    public List<AuthorResponse> viewAllAuthors() {
        List<AuthorResponse> responses = new ArrayList<>();
        for (Author author : authorRepository.findAll()) {
            responses.add(toResponse(author));
        }
        return responses;
    }

    public void deleteAuthor(Long id){
        if(!authorRepository.existsById(id)){
            throw new RuntimeException("Author not found with id: " + id);
        }
        authorRepository.deleteById(id);
    }

    public List<BookResponse> getBooksByAuthor(Long authorId) {

        if (!authorRepository.existsById(authorId)) {
            throw new RuntimeException("Author not found with id: " + authorId);
        }

        List<BookResponse> responses = new ArrayList<>();
        for (Book book : bookRepository.findByAuthorId(authorId)) {
            responses.add(toResponseBook(book));
        }
        return responses;
    }

    private BookResponse toResponseBook(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getCategory(),
                book.isAvailable(),
                book.getAuthor() != null ? book.getAuthor().getAuthorName() : null
        );

    }



}
