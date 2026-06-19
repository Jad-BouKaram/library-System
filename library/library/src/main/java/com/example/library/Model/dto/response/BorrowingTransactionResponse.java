package com.example.library.Model.dto.response;

import com.example.library.Model.enums.BorrowStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@Getter
@Setter

public class BorrowingTransactionResponse {

    private Long id;
    private String bookTitle;
    private String clientName;
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private BorrowStatus status;


}
