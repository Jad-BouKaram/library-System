package com.example.library.services;


import com.example.library.Model.dto.request.BorrowRequest;
import com.example.library.Model.dto.request.EmailRequest;
import com.example.library.Model.dto.request.ReturnRequest;
import com.example.library.Model.dto.response.BorrowingTransactionResponse;
import com.example.library.Model.entity.Book;
import com.example.library.Model.entity.BorrowingTransaction;
import com.example.library.Model.entity.Client;
import com.example.library.Model.enums.BorrowStatus;
import com.example.library.client.EmailClient;
import com.example.library.repository.BookRepository;
import com.example.library.repository.ClientRepository;
import com.example.library.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class BorrowingTransactionService {

    @Value("${borrower.transaction.limit}")
    private int transactionLimit;

    private final TransactionRepository borrowsRepository;
    private final BookRepository bookRepository;
    private final ClientRepository clientRepository;
    private final EmailClient emailClient;


    public BorrowingTransactionResponse toResponse(BorrowingTransaction borrow){
        //takes a BorrowingTransaction entity and turns it into a BorrowingTransactionResponse
        return new BorrowingTransactionResponse(
                borrow.getId(),
                borrow.getBook().getTitle(),
                borrow.getClient().getClientName(),
                borrow.getBorrowDate(),
                borrow.getReturnDate(),
                borrow.getStatus()
        );
    }
    @Transactional
    public BorrowingTransactionResponse borrowBook (BorrowRequest request){

        long activeBorrows = borrowsRepository.countByClient_ClientIdAndStatus(request.getClientId(), BorrowStatus.BORROWED);

        if (activeBorrows >= transactionLimit) {
            throw new RuntimeException(
                    "Borrower already has " + activeBorrows +
                            " active borrows (limit is " + transactionLimit + ")");
        }

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new RuntimeException( "Book not found with id: " +
                request.getBookId()));

        if(!book.isAvailable()){
           throw  new RuntimeException("Book isn't available");
        }

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + request.getClientId()));


        BorrowingTransaction borrow = new BorrowingTransaction(null,BorrowStatus.BORROWED,null,LocalDate.now(),book,client);

        book.setAvailable(false);
        bookRepository.save(book);

        String message = "Book " + book.getTitle() + " borrowed successfully";
        emailClient.sendEmail(new EmailRequest(client.getEmail(), message));

        return toResponse(borrowsRepository.save(borrow));

    }
    @Transactional
    public BorrowingTransactionResponse returnBook(ReturnRequest request) {

        BorrowingTransaction borrow = borrowsRepository.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + request.getTransactionId()));


        if (borrow.getStatus() == BorrowStatus.RETURNED) {
            throw new RuntimeException("This book has already been returned");
        }


        borrow.setStatus(BorrowStatus.RETURNED);
        borrow.setReturnDate(LocalDate.now());


        Book book = borrow.getBook();
        book.setAvailable(true);
        bookRepository.save(book);



        return toResponse(borrowsRepository.save(borrow));
    }


}
