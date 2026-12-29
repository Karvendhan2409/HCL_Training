package com.example.books;

import com.example.books.repository.AuthorRepository;
import com.example.books.repository.BookRepository;
import com.example.books.repository.LoanRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class BookService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "id",
            "title", "title",
            "author", "authorEntity.name",
            "isbn", "isbn",
            "genre", "genre",
            "available", "available",
            "version", "version");

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final LoanRepository loanRepository;

    public BookService(
            BookRepository bookRepository,
            AuthorRepository authorRepository,
            LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.loanRepository = loanRepository;
    }

    public Page<Book> findBooks(
            String query, String title, String author, String genre,
            int page, int size, String sort) {
        if (page < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "size must be between 1 and " + MAX_PAGE_SIZE);
        }
        String[] sortParts = sort.split(",", -1);
        if (sortParts.length != 2 || !SORT_FIELDS.containsKey(sortParts[0])) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "sort must be a supported field and direction, e.g. title,asc");
        }

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(sortParts[1]);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(BAD_REQUEST, "sort direction must be asc or desc");
        }

        return bookRepository.searchBooks(
                normalize(query),
                normalize(title),
                normalize(author),
                normalize(genre),
                PageRequest.of(page, size, Sort.by(direction, SORT_FIELDS.get(sortParts[0]))));
    }

    public Book findBook(long id) {
        return requireBook(id);
    }

    @Transactional
    public Book create(BookRequest request) {
        String authorName = request.author().trim();
        Author author = getOrCreateAuthor(authorName);
        Book book = new Book(
                request.title().trim(), author, request.isbn().trim(), request.genre().trim());
        author.addBook(book);
        return bookRepository.save(book);
    }

    @Transactional
    public Book replace(long id, BookRequest request) {
        Book book = requireBook(id);
        changeAuthor(book, request.author().trim());
        book.setTitle(request.title().trim());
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
            changeAuthor(book, updateField(request.author(), "author"));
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
    public Book borrow(long id, String borrower) {
        Book book = requireBook(id);
        if (!book.isAvailable()) {
            throw new ResponseStatusException(CONFLICT, "Book is already borrowed: " + id);
        }

        book.setAvailable(false);
        bookRepository.saveAndFlush(book);
        loanRepository.saveAndFlush(new Loan(book, borrower.trim(), Instant.now()));
        return book;
    }

    @Transactional
    public void delete(long id) {
        Book book = requireBook(id);
        if (!book.isAvailable()) {
            throw new ResponseStatusException(CONFLICT, "Cannot delete a borrowed book: " + id);
        }
        bookRepository.delete(book);
    }

    public List<Author> findAuthors() {
        return authorRepository.findAllWithBooks();
    }

    public List<Book> findBooksByAuthor(long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Author not found: " + authorId));
        List<Book> books = bookRepository.findByAuthorIdWithAuthor(author.getId());
        if (books.isEmpty()) {
            throw new ResponseStatusException(NOT_FOUND, "Author not found: " + authorId);
        }
        return books;
    }

    private Book requireBook(long id) {
        return bookRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Book not found: " + id));
    }

    private Author getOrCreateAuthor(String name) {
        return authorRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> authorRepository.save(new Author(name)));
    }

    private void changeAuthor(Book book, String authorName) {
        Author currentAuthor = book.getAuthorEntity();
        Author author = getOrCreateAuthor(authorName);
        currentAuthor.removeBook(book);
        author.addBook(book);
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
