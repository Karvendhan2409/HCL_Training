package com.example.library;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public final class LibraryModels {
    private LibraryModels() {
    }

    public enum MemberRole {
        STUDENT,
        TEACHER
    }

    public enum LoanStatus {
        ACTIVE,
        RETURNED
    }

    public record BookResponse(
            long id,
            String isbn,
            String title,
            String author,
            String category,
            int totalCopies,
            int availableCopies) {
    }

    public record CreateOrReplaceBookRequest(
            @NotBlank String isbn,
            @NotBlank String title,
            @NotBlank String author,
            @NotBlank String category,
            @Min(1) int totalCopies) {
    }

    public record PatchBookRequest(
            String title,
            String author,
            String category,
            @Min(1) Integer totalCopies) {
    }

    public record MemberResponse(
            long id,
            String memberCode,
            String fullName,
            String email,
            MemberRole role) {
    }

    public record CreateMemberRequest(
            @NotBlank String memberCode,
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotNull MemberRole role) {
    }

    public record LoanResponse(
            long id,
            long memberId,
            long bookId,
            String bookTitle,
            LocalDate borrowedDate,
            LocalDate dueDate,
            LocalDate returnedDate,
            LoanStatus status) {
    }

    public record CreateLoanRequest(
            @NotNull Long memberId,
            @NotNull Long bookId,
            @Min(1) Integer dueDays) {
    }

    public record PatchLoanRequest(
            LoanStatus status,
            LocalDate dueDate) {
    }

    public record PageResponse<T>(
            List<T> items,
            int page,
            int size,
            long totalItems,
            int totalPages) {
    }
}
