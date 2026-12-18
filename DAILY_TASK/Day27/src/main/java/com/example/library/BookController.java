package com.example.library;

import com.example.library.LibraryModels.BookResponse;
import com.example.library.LibraryModels.CreateOrReplaceBookRequest;
import com.example.library.LibraryModels.PageResponse;
import com.example.library.LibraryModels.PatchBookRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {
    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<BookResponse>> listBooks(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false, name = "q") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(libraryService.listBooks(category, available, query, page, size));
    }

    @GetMapping("/{bookId}")
    public ResponseEntity<BookResponse> getBook(@PathVariable long bookId) {
        return ResponseEntity.ok(libraryService.getBook(bookId));
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody CreateOrReplaceBookRequest request) {
        BookResponse created = libraryService.createBook(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{bookId}")
    public ResponseEntity<BookResponse> replaceBook(
            @PathVariable long bookId,
            @Valid @RequestBody CreateOrReplaceBookRequest request) {
        return ResponseEntity.ok(libraryService.replaceBook(bookId, request));
    }

    @PatchMapping("/{bookId}")
    public ResponseEntity<BookResponse> patchBook(
            @PathVariable long bookId,
            @Valid @RequestBody PatchBookRequest request) {
        return ResponseEntity.ok(libraryService.patchBook(bookId, request));
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> deleteBook(@PathVariable long bookId) {
        libraryService.deleteBook(bookId);
        return ResponseEntity.noContent().build();
    }
}
