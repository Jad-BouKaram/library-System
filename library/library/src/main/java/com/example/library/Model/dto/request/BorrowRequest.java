package com.example.library.Model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter

public class BorrowRequest {

    @Schema(example = "1", description = "The id of the book to borrow")
    @NotNull
    private Long bookId;

    @Schema(example = "1", description = "The id of the borrower")
    @NotNull
    private Long clientId;

}