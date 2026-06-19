package com.example.library.Model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmailRequest {

    @Schema(example = "mario.rossi@example.com", description = "Where to send the email")
    private String email;

    @Schema(example = "Book 1984 borrowed successfully", description = "The message text")
    private String message;
}
