package com.example.books.repository;

import com.example.books.Book;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Query("SELECT b FROM Book b JOIN FETCH b.authorEntity WHERE b.id = :id")
    Optional<Book> findByIdWithAuthor(@Param("id") long id);

    @Query(value = """
            SELECT b FROM Book b JOIN FETCH b.authorEntity
            WHERE (:query IS NULL
                OR LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.authorEntity.name) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.genre) LIKE LOWER(CONCAT('%', :query, '%')))
            AND (:title IS NULL OR LOWER(b.title) = LOWER(:title))
            AND (:author IS NULL OR LOWER(b.authorEntity.name) LIKE LOWER(CONCAT('%', :author, '%')))
            AND (:genre IS NULL OR LOWER(b.genre) = LOWER(:genre))
            """, countQuery = """
            SELECT COUNT(b) FROM Book b JOIN b.authorEntity
            WHERE (:query IS NULL
                OR LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.authorEntity.name) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.genre) LIKE LOWER(CONCAT('%', :query, '%')))
            AND (:title IS NULL OR LOWER(b.title) = LOWER(:title))
            AND (:author IS NULL OR LOWER(b.authorEntity.name) LIKE LOWER(CONCAT('%', :author, '%')))
            AND (:genre IS NULL OR LOWER(b.genre) = LOWER(:genre))
            """)
    Page<Book> searchBooks(
            @Param("query") String query,
            @Param("title") String title,
            @Param("author") String author,
            @Param("genre") String genre,
            Pageable pageable);

    @Query("SELECT b FROM Book b JOIN FETCH b.authorEntity "
            + "WHERE b.authorEntity.id = :authorId ORDER BY b.id")
    java.util.List<Book> findByAuthorIdWithAuthor(@Param("authorId") long authorId);
}
