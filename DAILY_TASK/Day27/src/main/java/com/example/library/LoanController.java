package com.example.library;

import com.example.library.LibraryModels.CreateLoanRequest;
import com.example.library.LibraryModels.LoanResponse;
import com.example.library.LibraryModels.PatchLoanRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {
    private final LibraryService libraryService;

    public LoanController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponse> getLoan(@PathVariable long loanId) {
        return ResponseEntity.ok(libraryService.getLoan(loanId));
    }

    @PostMapping
    public ResponseEntity<LoanResponse> createLoan(
            @Valid @RequestBody CreateLoanRequest request) {
        LoanResponse created = libraryService.createLoan(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{loanId}")
    public ResponseEntity<LoanResponse> patchLoan(
            @PathVariable long loanId,
            @Valid @RequestBody PatchLoanRequest request) {
        return ResponseEntity.ok(libraryService.patchLoan(loanId, request));
    }
}
