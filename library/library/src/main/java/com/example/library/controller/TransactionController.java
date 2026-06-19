package com.example.library.controller;


import com.example.library.Model.dto.request.BorrowRequest;
import com.example.library.Model.dto.request.ReturnRequest;
import com.example.library.Model.dto.response.BorrowingTransactionResponse;
import com.example.library.services.BorrowingTransactionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transaction")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Borrow and return books")


public class TransactionController {



    private final BorrowingTransactionService transactionService;

    @PostMapping("/borrow")
    public ResponseEntity<BorrowingTransactionResponse> borrow(@Valid @RequestBody BorrowRequest request) {
        return ResponseEntity.ok(transactionService.borrowBook(request));
    }

    @PatchMapping("/return")
    public ResponseEntity<BorrowingTransactionResponse> returnBook(@RequestBody ReturnRequest request) {
        return ResponseEntity.ok(transactionService.returnBook(request));
    }

}
