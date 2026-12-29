package com.example.books;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.Version;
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonIgnore
    private Author authorEntity;

    @Column(nullable = false, length = 20)
    private String isbn;

    @Column(nullable = false, length = 100)
    private String genre;

    @Column(nullable = false)
    private boolean available = true;

    @Version
    @Column(nullable = false)
    private long version;

    protected Book() {
    }

    public Book(String title, Author author, String isbn, String genre) {
        this.title = title;
        this.authorEntity = author;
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
    @JsonProperty(value = "author", access = JsonProperty.Access.READ_ONLY)
    public String getAuthor() {
        return authorEntity.getName();
    }

    public void assignAuthor(Author author) {
        this.authorEntity = author;
    }

    @JsonIgnore
    public Author getAuthorEntity() {
        return authorEntity;
    }

    @Schema(description = "Whether the book can currently be borrowed.", example = "true")
    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Schema(description = "Optimistic-lock version.", example = "0")
    public long getVersion() {
        return version;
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
}
