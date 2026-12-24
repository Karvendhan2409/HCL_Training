package com.example.books;

import com.example.books.repository.AuthorRepository;
import com.example.books.repository.BookRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public List<Book> findBooks(String query, String title, String author, String genre) {
        String normalizedQuery = normalize(query);
        String normalizedTitle = normalize(title);
        String normalizedAuthor = normalize(author);
        String normalizedGenre = normalize(genre);

        if (normalizedQuery == null && normalizedTitle == null && normalizedGenre == null
                && normalizedAuthor != null) {
            return bookRepository.findByAuthorContainingIgnoreCase(normalizedAuthor).stream()
                    .sorted(Comparator.comparing(Book::getId))
                    .toList();
        }
        return bookRepository.searchBooks(
                normalizedQuery, normalizedTitle, normalizedAuthor, normalizedGenre);
    }

    public Book findBook(long id) {
        return requireBook(id);
    }

    @Transactional
    public Book create(BookRequest request) {
        String authorName = request.author().trim();
        Author author = getOrCreateAuthor(authorName);
        return bookRepository.save(new Book(
                request.title().trim(),
                authorName,
                author.getId(),
                request.isbn().trim(),
                request.genre().trim()));
    }

    @Transactional
    public Book replace(long id, BookRequest request) {
        Book book = requireBook(id);
        String authorName = request.author().trim();
        Author author = getOrCreateAuthor(authorName);
        book.setTitle(request.title().trim());
        book.setAuthor(authorName);
        book.setAuthorId(author.getId());
        book.setIsbn(request.isbn().trim());
        book.setGenre(request.genre().trim());
        return bookRepository.save(book);
    }

    @Transactional
    public Book patch(long id, BookPatchRequest request) {
        Book book = requireBook(id);
        if (request.title() == null && request.author() == null
                && request.isbn() == null && request.genre() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Provide at least one book field to update");
        }

        if (request.title() != null) {
            book.setTitle(updateField(request.title(), "title"));
        }
        if (request.author() != null) {
            String authorName = updateField(request.author(), "author");
            Author author = getOrCreateAuthor(authorName);
            book.setAuthor(authorName);
            book.setAuthorId(author.getId());
        }
        if (request.isbn() != null) {
            book.setIsbn(updateField(request.isbn(), "isbn"));
        }
        if (request.genre() != null) {
            book.setGenre(updateField(request.genre(), "genre"));
        }
        return bookRepository.save(book);
    }

    @Transactional
    public void delete(long id) {
        bookRepository.delete(requireBook(id));
    }

    public List<Author> findAuthors() {
        List<Long> activeAuthorIds = bookRepository.findActiveAuthorIds();
        return authorRepository.findAllById(activeAuthorIds).stream()
                .sorted(Comparator.comparing(Author::getId))
                .toList();
    }

    public List<Book> findBooksByAuthor(long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Author not found: " + authorId));
        List<Book> books = bookRepository.findByAuthorIdOrderByIdAsc(author.getId());
        if (books.isEmpty()) {
            throw new ResponseStatusException(NOT_FOUND, "Author not found: " + authorId);
        }
        return books;
    }

    private Book requireBook(long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Book not found: " + id));
    }

    private Author getOrCreateAuthor(String name) {
        return authorRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> authorRepository.save(new Author(name)));
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static String updateField(String value, String field) {
        if (value.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, field + " must not be blank");
        }
        return value.trim();
    }
}
