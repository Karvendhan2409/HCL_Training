package com.example.library;

import com.example.library.LibraryModels.CreateMemberRequest;
import com.example.library.LibraryModels.LoanResponse;
import com.example.library.LibraryModels.LoanStatus;
import com.example.library.LibraryModels.MemberResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {
    private final LibraryService libraryService;

    public MemberController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<MemberResponse> getMember(@PathVariable long memberId) {
        return ResponseEntity.ok(libraryService.getMember(memberId));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> createMember(
            @Valid @RequestBody CreateMemberRequest request) {
        MemberResponse created = libraryService.createMember(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{memberId}/loans")
    public ResponseEntity<List<LoanResponse>> listMemberLoans(
            @PathVariable long memberId,
            @RequestParam(required = false) LoanStatus status) {
        return ResponseEntity.ok(libraryService.listMemberLoans(memberId, status));
    }
}
