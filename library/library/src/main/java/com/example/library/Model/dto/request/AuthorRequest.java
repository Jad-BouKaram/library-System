package com.example.library.Model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter

public class AuthorRequest {

    @Schema(example = "George Orwell", description = "The author's name")
    @NotBlank
    private String name;

    @Schema(example = "English writer, born 1903.", description = "Short biography (optional)")
    private String biography;

}
