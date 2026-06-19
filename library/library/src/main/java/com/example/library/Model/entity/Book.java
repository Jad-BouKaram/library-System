package com.example.library.Model.entity;

import com.example.library.Model.enums.Category;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "book")

public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Long id;

    @Column(name = "isbn" , unique = true , nullable = false)
    private String isbn;

    @Column(name ="title", nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "category" , nullable = false)
    private Category category;

    @Column(name = "available" , nullable = false)
    private boolean available;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private Author author;




}
