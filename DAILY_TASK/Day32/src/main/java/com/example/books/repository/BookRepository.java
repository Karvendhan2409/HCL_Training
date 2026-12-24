package com.example.books.repository;

import com.example.books.Book;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByAuthorIdOrderByIdAsc(long authorId);

    @Query("SELECT DISTINCT b.authorId FROM Book b ORDER BY b.authorId")
    List<Long> findActiveAuthorIds();

    @Query("""
            SELECT b FROM Book b
            WHERE (:query IS NULL
                OR LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.genre) LIKE LOWER(CONCAT('%', :query, '%')))
            AND (:title IS NULL OR LOWER(b.title) = LOWER(:title))
            AND (:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%')))
            AND (:genre IS NULL OR LOWER(b.genre) = LOWER(:genre))
            ORDER BY b.id
            """)
    List<Book> searchBooks(
            @Param("query") String query,
            @Param("title") String title,
            @Param("author") String author,
            @Param("genre") String genre);
}
