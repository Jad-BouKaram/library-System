package com.example.library.Model.dto.response;

import com.example.library.Model.enums.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter

public class BookResponse {

    private Long id;
    private String isbn;
    private String title;
    private Category category;
    private Boolean available;
    private String authorName;
}
