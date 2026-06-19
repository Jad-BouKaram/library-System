package com.example.library.services;

import com.example.library.Model.dto.request.BookRequest;
import com.example.library.Model.dto.response.BookResponse;
import com.example.library.Model.entity.Author;
import com.example.library.Model.entity.Book;
import com.example.library.Model.enums.Category;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final OpenLibraryClient openLibraryClient;

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getCategory(),
                book.isAvailable(),
                book.getAuthor() != null ? book.getAuthor().getAuthorName() : null
        );

    }
    @Operation(summary = "Create a book")
    public BookResponse addBook(BookRequest request){
        log.info("Creating the book by ISBN : {}" , request.getIsbn());

        String authorName = openLibraryClient.fetchAuthorName(request.getIsbn());
        Author author = null;

        if (authorName != null) {


            List<Author> existing = authorRepository.findByAuthorName(authorName);

            if (!existing.isEmpty()) {

                author = existing.get(0);
            } else {

                author = new Author();
                author.setAuthorName(authorName);
                author =authorRepository.save(author);
            }
        }

        Book book = new Book(null, request.getIsbn(), request.getTitle(),
                request.getCategory(), true, author);

        return toResponse(bookRepository.save(book));


    }

    public BookResponse updateBook(Long id , BookRequest request){
        Book book = bookRepository.findById(id).orElseThrow(() -> new RuntimeException( "id not valid:" +
                id));


        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getCategory() != null) {
            book.setCategory(request.getCategory());
        }

        return toResponse(bookRepository.save(book));

    }

    public BookResponse viewBook(Long id){

        Book book = bookRepository.findById(id).orElseThrow(() -> new RuntimeException( "Book not found with id: " +
                id));

        return toResponse(book);

    }

    public List<BookResponse> viewAllBooks() {
        List<BookResponse> responses = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            responses.add(toResponse(book));
        }
        return responses;
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    public List<BookResponse> searchByTitle(String title) {
        List<Book> books = bookRepository.findByTitleContainingIgnoreCase(title);

        List<BookResponse> responses = new ArrayList<>();
        for (Book book : books) {
            responses.add(toResponse(book));
        }
        return responses;
    }

    public List<BookResponse> searchByCategory(Category category) {
        List<Book> books = bookRepository.findByCategory(category);

        List<BookResponse> responses = new ArrayList<>();
        for (Book book : books) {
            responses.add(toResponse(book));
        }
        return responses;
    }

    public List<BookResponse> searchByAuthor(Long authorId) {
        List<Book> books = bookRepository.findByAuthorId(authorId);

        List<BookResponse> responses = new ArrayList<>();
        for (Book book : books) {
            responses.add(toResponse(book));
        }
        return responses;
    }











}
