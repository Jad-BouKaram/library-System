package com.example.library.Model.dto.request;

import com.example.library.Model.enums.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter

public class BookRequest {


    @Schema(example = "1984", description = "The title of the book")
    @NotBlank
    private String title;

    @Schema(example = "9780451526538", description = "The ISBN (must be unique)")
    @NotBlank
    private String isbn;

    @Schema(example = "FICTION", description = "Category: FICTION, NON_FICTION, SCIENCE, or HISTORY")
    @NotNull
    private Category category;
    private Long authorId;
}
