package com.example.books;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class BookService {
    private final Map<Long, StoredBook> books = new ConcurrentHashMap<>();
    private final Map<String, Author> authorsByName = new ConcurrentHashMap<>();
    private final Map<Long, Author> authorsById = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final AtomicLong authorSequence = new AtomicLong();

    public List<Book> findBooks(String query, String title, String author, String genre) {
        return books.values().stream()
                .map(StoredBook::book)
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
        return requireBook(id).book();
    }

    public synchronized Book create(BookRequest request) {
        long id = idSequence.incrementAndGet();
        Book book = toBook(id, request);
        Author author = getOrCreateAuthor(book.author());
        books.put(id, new StoredBook(book, author.id()));
        return book;
    }

    public synchronized Book replace(long id, BookRequest request) {
        requireBook(id);
        Book updated = toBook(id, request);
        Author author = getOrCreateAuthor(updated.author());
        books.put(id, new StoredBook(updated, author.id()));
        return updated;
    }

    public synchronized Book patch(long id, BookPatchRequest request) {
        StoredBook existing = requireBook(id);
        if (request.title() == null && request.author() == null
                && request.isbn() == null && request.genre() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Provide at least one book field to update");
        }

        Book current = existing.book();
        String title = updateField(request.title(), current.title(), "title");
        String authorName = updateField(request.author(), current.author(), "author");
        String isbn = updateField(request.isbn(), current.isbn(), "isbn");
        String genre = updateField(request.genre(), current.genre(), "genre");
        Author author = getOrCreateAuthor(authorName);
        Book updated = new Book(id, title, authorName, isbn, genre);
        books.put(id, new StoredBook(updated, author.id()));
        return updated;
    }

    public synchronized void delete(long id) {
        if (books.remove(id) == null) {
            throw new ResponseStatusException(NOT_FOUND, "Book not found: " + id);
        }
    }

    public List<Author> findAuthors() {
        Set<Long> activeAuthorIds = books.values().stream()
                .map(StoredBook::authorId)
                .collect(Collectors.toSet());
        return activeAuthorIds.stream()
                .map(authorsById::get)
                .sorted(Comparator.comparingLong(Author::id))
                .toList();
    }

    public List<Book> findBooksByAuthor(long authorId) {
        requireActiveAuthor(authorId);
        return books.values().stream()
                .filter(book -> book.authorId() == authorId)
                .map(StoredBook::book)
                .sorted(Comparator.comparingLong(Book::id))
                .toList();
    }

    private StoredBook requireBook(long id) {
        StoredBook book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(NOT_FOUND, "Book not found: " + id);
        }
        return book;
    }

    private Author requireActiveAuthor(long id) {
        Author author = authorsById.get(id);
        boolean hasBooks = books.values().stream().anyMatch(book -> book.authorId() == id);
        if (author == null || !hasBooks) {
            throw new ResponseStatusException(NOT_FOUND, "Author not found: " + id);
        }
        return author;
    }

    private Author getOrCreateAuthor(String name) {
        String key = name.trim().toLowerCase(Locale.ROOT);
        return authorsByName.computeIfAbsent(key, ignored -> {
            Author author = new Author(authorSequence.incrementAndGet(), name.trim());
            authorsById.put(author.id(), author);
            return author;
        });
    }

    private static String updateField(String value, String existing, String field) {
        if (value == null) {
            return existing;
        }
        if (value.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, field + " must not be blank");
        }
        return value.trim();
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
                || value.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }

    private static boolean matches(String value, String filter) {
        return filter == null || filter.isBlank()
                || value.equalsIgnoreCase(filter.trim());
    }

    private record StoredBook(Book book, long authorId) {
    }
}
