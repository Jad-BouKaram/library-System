package com.example.library.Model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter

public class ClientRequest {

    @Schema(example = "Mario Rossi", description = "The borrower's name")
    @NotBlank
    private String name;

    @Schema(example = "mario.rossi@example.com", description = "Email (must be valid)")
    @NotBlank
    @Email
    private String email;

    @Schema(example = "+393331234567", description = "Phone number")
    @NotBlank
    private String phoneNumber;

}
