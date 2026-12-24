package com.example.books;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
@Schema(description = "A book persisted in the MySQL catalog.")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 200)
    private String author;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Column(nullable = false, length = 20)
    private String isbn;

    @Column(nullable = false, length = 100)
    private String genre;

    protected Book() {
    }

    public Book(String title, String author, Long authorId, String isbn, String genre) {
        this.title = title;
        this.author = author;
        this.authorId = authorId;
        this.isbn = isbn;
        this.genre = genre;
    }

    @Schema(description = "Generated book ID.", example = "1")
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Schema(description = "Book title.", example = "The Hobbit")
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Schema(description = "Author's display name.", example = "J. R. R. Tolkien")
    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    @JsonIgnore
    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }
}
