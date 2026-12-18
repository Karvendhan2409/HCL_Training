package com.example.library;

import com.example.library.LibraryExceptions.BadRequestException;
import com.example.library.LibraryExceptions.ConflictException;
import com.example.library.LibraryExceptions.ResourceNotFoundException;
import com.example.library.LibraryModels.BookResponse;
import com.example.library.LibraryModels.CreateLoanRequest;
import com.example.library.LibraryModels.CreateMemberRequest;
import com.example.library.LibraryModels.CreateOrReplaceBookRequest;
import com.example.library.LibraryModels.LoanResponse;
import com.example.library.LibraryModels.LoanStatus;
import com.example.library.LibraryModels.MemberResponse;
import com.example.library.LibraryModels.MemberRole;
import com.example.library.LibraryModels.PageResponse;
import com.example.library.LibraryModels.PatchBookRequest;
import com.example.library.LibraryModels.PatchLoanRequest;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class LibraryService {
    private static final int DEFAULT_LOAN_DAYS = 14;

    private final Map<Long, BookResponse> books = new ConcurrentHashMap<>();
    private final Map<Long, MemberResponse> members = new ConcurrentHashMap<>();
    private final Map<Long, LoanResponse> loans = new ConcurrentHashMap<>();

    private final AtomicLong bookSequence = new AtomicLong();
    private final AtomicLong memberSequence = new AtomicLong();
    private final AtomicLong loanSequence = new AtomicLong();

    public LibraryService() {
        resetSampleData();
    }

    public synchronized void resetSampleData() {
        books.clear();
        members.clear();
        loans.clear();
        bookSequence.set(0);
        memberSequence.set(0);
        loanSequence.set(0);

        saveInitialBook("978-0132350884", "Clean Code", "Robert C. Martin", "Computer Science", 3, 2);
        saveInitialBook("978-0201633610", "Design Patterns", "Gamma et al.", "Computer Science", 2, 2);
        saveInitialBook("978-0553380163", "A Brief History of Time", "Stephen Hawking", "Science", 1, 0);
        saveInitialBook("978-0143127741", "Cosmos", "Carl Sagan", "Science", 4, 4);
        saveInitialBook("978-0061120084", "To Kill a Mockingbird", "Harper Lee", "Literature", 2, 2);

        saveInitialMember("STU-101", "Aarav Sharma", "aarav@school.edu", MemberRole.STUDENT);
        saveInitialMember("STU-102", "Diya Nair", "diya@school.edu", MemberRole.STUDENT);
        saveInitialMember("STF-201", "Meena Iyer", "meena@school.edu", MemberRole.TEACHER);

        long loan1 = loanSequence.incrementAndGet();
        loans.put(loan1, new LoanResponse(
                loan1, 1L, 1L, "Clean Code",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15), null, LoanStatus.ACTIVE));
        long loan2 = loanSequence.incrementAndGet();
        loans.put(loan2, new LoanResponse(
                loan2, 2L, 3L, "A Brief History of Time",
                LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 17), null, LoanStatus.ACTIVE));
    }

    private void saveInitialBook(
            String isbn, String title, String author, String category, int total, int available) {
        long id = bookSequence.incrementAndGet();
        books.put(id, new BookResponse(id, isbn, title, author, category, total, available));
    }

    private void saveInitialMember(String code, String name, String email, MemberRole role) {
        long id = memberSequence.incrementAndGet();
        members.put(id, new MemberResponse(id, code, name, email, role));
    }

    public PageResponse<BookResponse> listBooks(
            String category, Boolean available, String query, int page, int size) {
        if (page < 0 || size <= 0 || size > 100) {
            throw new BadRequestException("page must be >= 0 and size must be between 1 and 100");
        }
        List<BookResponse> filtered = books.values().stream()
                .filter(b -> category == null || category.isBlank()
                        || b.category().equalsIgnoreCase(category.trim()))
                .filter(b -> available == null
                        || (available ? b.availableCopies() > 0 : b.availableCopies() == 0))
                .filter(b -> query == null || query.isBlank()
                        || b.title().toLowerCase().contains(query.trim().toLowerCase())
                        || b.author().toLowerCase().contains(query.trim().toLowerCase()))
                .sorted(Comparator.comparing(BookResponse::title).thenComparingLong(BookResponse::id))
                .toList();
        return paginate(filtered, page, size);
    }

    public BookResponse getBook(long bookId) {
        BookResponse book = books.get(bookId);
        if (book == null) {
            throw new ResourceNotFoundException("Book not found: " + bookId);
        }
        return book;
    }

    public synchronized BookResponse createBook(CreateOrReplaceBookRequest request) {
        boolean duplicateIsbn = books.values().stream()
                .anyMatch(b -> b.isbn().equalsIgnoreCase(request.isbn().trim()));
        if (duplicateIsbn) {
            throw new ConflictException("Book with ISBN already exists: " + request.isbn());
        }
        long id = bookSequence.incrementAndGet();
        BookResponse created = new BookResponse(
                id,
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.totalCopies(),
                request.totalCopies());
        books.put(id, created);
        return created;
    }

    public synchronized BookResponse replaceBook(long bookId, CreateOrReplaceBookRequest request) {
        BookResponse existing = getBook(bookId);
        int checkedOut = existing.totalCopies() - existing.availableCopies();
        if (request.totalCopies() < checkedOut) {
            throw new ConflictException(
                    "totalCopies (" + request.totalCopies() + ") cannot be less than checked out (" + checkedOut + ")");
        }
        boolean duplicateIsbn = books.values().stream()
                .anyMatch(b -> b.id() != bookId && b.isbn().equalsIgnoreCase(request.isbn().trim()));
        if (duplicateIsbn) {
            throw new ConflictException("Book with ISBN already exists: " + request.isbn());
        }
        BookResponse updated = new BookResponse(
                bookId,
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.totalCopies(),
                request.totalCopies() - checkedOut);
        books.put(bookId, updated);
        return updated;
    }

    public synchronized BookResponse patchBook(long bookId, PatchBookRequest request) {
        BookResponse existing = getBook(bookId);
        int checkedOut = existing.totalCopies() - existing.availableCopies();
        int newTotal = request.totalCopies() != null ? request.totalCopies() : existing.totalCopies();
        if (newTotal < checkedOut) {
            throw new ConflictException(
                    "totalCopies (" + newTotal + ") cannot be less than checked out (" + checkedOut + ")");
        }
        BookResponse updated = new BookResponse(
                bookId,
                existing.isbn(),
                request.title() != null && !request.title().isBlank()
                        ? request.title().trim() : existing.title(),
                request.author() != null && !request.author().isBlank()
                        ? request.author().trim() : existing.author(),
                request.category() != null && !request.category().isBlank()
                        ? request.category().trim() : existing.category(),
                newTotal,
                newTotal - checkedOut);
        books.put(bookId, updated);
        return updated;
    }

    public synchronized void deleteBook(long bookId) {
        getBook(bookId);
        boolean hasActiveLoans = loans.values().stream()
                .anyMatch(l -> l.bookId() == bookId && l.status() == LoanStatus.ACTIVE);
        if (hasActiveLoans) {
            throw new ConflictException("Cannot delete book with active loans: " + bookId);
        }
        books.remove(bookId);
    }

    public MemberResponse getMember(long memberId) {
        MemberResponse member = members.get(memberId);
        if (member == null) {
            throw new ResourceNotFoundException("Member not found: " + memberId);
        }
        return member;
    }

    public synchronized MemberResponse createMember(CreateMemberRequest request) {
        boolean duplicate = members.values().stream().anyMatch(m ->
                m.memberCode().equalsIgnoreCase(request.memberCode().trim())
                        || m.email().equalsIgnoreCase(request.email().trim()));
        if (duplicate) {
            throw new ConflictException("Member code or email already registered");
        }
        long id = memberSequence.incrementAndGet();
        MemberResponse created = new MemberResponse(
                id,
                request.memberCode().trim(),
                request.fullName().trim(),
                request.email().trim(),
                request.role());
        members.put(id, created);
        return created;
    }

    public List<LoanResponse> listMemberLoans(long memberId, LoanStatus status) {
        getMember(memberId);
        return loans.values().stream()
                .filter(l -> l.memberId() == memberId)
                .filter(l -> status == null || l.status() == status)
                .sorted(Comparator.comparingLong(LoanResponse::id))
                .toList();
    }

    public LoanResponse getLoan(long loanId) {
        LoanResponse loan = loans.get(loanId);
        if (loan == null) {
            throw new ResourceNotFoundException("Loan not found: " + loanId);
        }
        return loan;
    }

    public synchronized LoanResponse createLoan(CreateLoanRequest request) {
        getMember(request.memberId());
        BookResponse book = getBook(request.bookId());
        if (book.availableCopies() <= 0) {
            throw new ConflictException("No available copies for book: " + book.title());
        }
        int days = request.dueDays() != null ? request.dueDays() : DEFAULT_LOAN_DAYS;
        LocalDate borrowed = LocalDate.now();
        long loanId = loanSequence.incrementAndGet();
        LoanResponse loan = new LoanResponse(
                loanId,
                request.memberId(),
                book.id(),
                book.title(),
                borrowed,
                borrowed.plusDays(days),
                null,
                LoanStatus.ACTIVE);
        loans.put(loanId, loan);
        books.put(book.id(), new BookResponse(
                book.id(),
                book.isbn(),
                book.title(),
                book.author(),
                book.category(),
                book.totalCopies(),
                book.availableCopies() - 1));
        return loan;
    }

    public synchronized LoanResponse patchLoan(long loanId, PatchLoanRequest request) {
        LoanResponse existing = getLoan(loanId);
        if (request.status() == LoanStatus.RETURNED) {
            if (existing.status() == LoanStatus.RETURNED) {
                throw new ConflictException("Loan is already returned: " + loanId);
            }
            BookResponse book = getBook(existing.bookId());
            books.put(book.id(), new BookResponse(
                    book.id(),
                    book.isbn(),
                    book.title(),
                    book.author(),
                    book.category(),
                    book.totalCopies(),
                    Math.min(book.totalCopies(), book.availableCopies() + 1)));
            LoanResponse returned = new LoanResponse(
                    existing.id(),
                    existing.memberId(),
                    existing.bookId(),
                    existing.bookTitle(),
                    existing.borrowedDate(),
                    existing.dueDate(),
                    LocalDate.now(),
                    LoanStatus.RETURNED);
            loans.put(loanId, returned);
            return returned;
        }
        if (request.dueDate() != null) {
            if (existing.status() == LoanStatus.RETURNED) {
                throw new ConflictException("Cannot extend due date of returned loan: " + loanId);
            }
            LoanResponse renewed = new LoanResponse(
                    existing.id(),
                    existing.memberId(),
                    existing.bookId(),
                    existing.bookTitle(),
                    existing.borrowedDate(),
                    request.dueDate(),
                    existing.returnedDate(),
                    existing.status());
            loans.put(loanId, renewed);
            return renewed;
        }
        throw new BadRequestException("Provide status=RETURNED or dueDate");
    }

    private static <T> PageResponse<T> paginate(List<T> all, int page, int size) {
        int totalItems = all.size();
        int totalPages = totalItems == 0 ? 0 : (int) Math.ceil((double) totalItems / size);
        int fromIndex = Math.min(page * size, totalItems);
        int toIndex = Math.min(fromIndex + size, totalItems);
        return new PageResponse<>(all.subList(fromIndex, toIndex), page, size, totalItems, totalPages);
    }
}
