package com.example.books;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class BookService {
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    public List<Book> findBooks(String query, String title, String author, String genre) {
        return books.values().stream()
                .filter(book -> contains(book.title(), query)
                        || contains(book.author(), query)
                        || contains(book.isbn(), query)
                        || contains(book.genre(), query))
                .filter(book -> matches(book.title(), title))
                .filter(book -> matches(book.author(), author))
                .filter(book -> matches(book.genre(), genre))
                .sorted(Comparator.comparingLong(Book::id))
                .toList();
    }

    public Book findBook(long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(NOT_FOUND, "Book not found: " + id);
        }
        return book;
    }

    public Book create(BookRequest request) {
        long id = idSequence.incrementAndGet();
        Book book = toBook(id, request);
        books.put(id, book);
        return book;
    }

    public Book replace(long id, BookRequest request) {
        findBook(id);
        Book updated = toBook(id, request);
        books.put(id, updated);
        return updated;
    }

    public void delete(long id) {
        if (books.remove(id) == null) {
            throw new ResponseStatusException(NOT_FOUND, "Book not found: " + id);
        }
    }

    private static Book toBook(long id, BookRequest request) {
        return new Book(
                id,
                request.title().trim(),
                request.author().trim(),
                request.isbn().trim(),
                request.genre().trim());
    }

    private static boolean contains(String value, String query) {
        return query == null || query.isBlank()
                || value.toLowerCase().contains(query.trim().toLowerCase());
    }

    private static boolean matches(String value, String filter) {
        return filter == null || filter.isBlank()
                || value.equalsIgnoreCase(filter.trim());
    }
}
