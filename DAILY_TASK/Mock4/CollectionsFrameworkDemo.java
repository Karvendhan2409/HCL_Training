package Mock4;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;

public class CollectionsFrameworkDemo {
    public static void main(String[] args) {
        List<Book> books = sampleBooks();

        System.out.println("Catalog in insertion order (ArrayList, enhanced for):");
        for (Book book : books) {
            System.out.println("- " + book.title());
        }

        System.out.println("\nSorted by natural order (Comparable: title):");
        sortedByTitle(books).forEach(book -> System.out.println("- " + book.title()));

        System.out.println("\nSorted by author (Comparator):");
        sortedByAuthor(books).forEach(book ->
                System.out.println("- " + book.author() + ": " + book.title()));

        Set<String> genres = uniqueGenres(books);
        System.out.println("\nUnique genres (HashSet):");
        genres.forEach(genre -> System.out.println("- " + genre));

        Map<String, Book> booksByIsbn = indexByIsbn(books);
        System.out.println("\nHashMap lookup ISBN-102: " + booksByIsbn.get("ISBN-102").title());
        System.out.println("Genre counts from HashMap (unordered):");
        for (Map.Entry<String, Integer> entry : genreCountsWithHashMap(books).entrySet()) {
            System.out.printf("- %s: %d%n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nGenre counts from TreeMap (key-sorted):");
        for (Map.Entry<String, Integer> entry : genreCountsWithTreeMap(books).entrySet()) {
            System.out.printf("- %s: %d%n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nRemove books rated below 3 (Iterator.remove):");
        removeLowRated(books, 3).forEach(book -> System.out.println("- " + book.title()));

        Queue<String> holdRequests = new ArrayDeque<>(
                List.of("Avery", "Blake", "Casey"));
        System.out.println("\nServe hold requests (Queue, FIFO):");
        for (String member : serveQueue(holdRequests)) {
            System.out.println("- " + member);
        }
    }

    static List<Book> sampleBooks() {
        return List.of(
                new Book("ISBN-101", "Clean Code", "Robert Martin", "Software", 4),
                new Book("ISBN-102", "Effective Java", "Joshua Bloch", "Software", 5),
                new Book("ISBN-103", "Dune", "Frank Herbert", "Science Fiction", 3),
                new Book("ISBN-104", "The Hobbit", "J.R.R. Tolkien", "Fantasy", 2),
                new Book("ISBN-105", "Foundation", "Isaac Asimov", "Science Fiction", 4));
    }

    static List<Book> sortedByTitle(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        sorted.sort(Comparator.naturalOrder());
        return List.copyOf(sorted);
    }

    static List<Book> sortedByAuthor(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        sorted.sort(Comparator.comparing(Book::author, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Book::title, String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(sorted);
    }

    static Set<String> uniqueGenres(List<Book> books) {
        Set<String> genres = new HashSet<>();
        for (Book book : books) {
            genres.add(book.genre());
        }
        return Set.copyOf(genres);
    }

    static Map<String, Book> indexByIsbn(List<Book> books) {
        Map<String, Book> booksByIsbn = new HashMap<>();
        for (Book book : books) {
            if (booksByIsbn.putIfAbsent(book.isbn(), book) != null) {
                throw new IllegalArgumentException("Duplicate ISBN: " + book.isbn());
            }
        }
        return Map.copyOf(booksByIsbn);
    }

    static Map<String, Integer> genreCountsWithHashMap(List<Book> books) {
        Map<String, Integer> counts = new HashMap<>();
        for (Book book : books) {
            counts.merge(book.genre(), 1, Integer::sum);
        }
        return Map.copyOf(counts);
    }

    static Map<String, Integer> genreCountsWithTreeMap(List<Book> books) {
        Map<String, Integer> counts = new TreeMap<>();
        for (Book book : books) {
            counts.merge(book.genre(), 1, Integer::sum);
        }
        return counts;
    }

    static List<Book> removeLowRated(List<Book> books, int minimumRating) {
        if (minimumRating < 1 || minimumRating > 5) {
            throw new IllegalArgumentException("Minimum rating must be between 1 and 5");
        }
        List<Book> filtered = new ArrayList<>(books);
        Iterator<Book> iterator = filtered.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().rating() < minimumRating) {
                iterator.remove();
            }
        }
        return List.copyOf(filtered);
    }

    static List<String> serveQueue(Queue<String> requests) {
        List<String> served = new ArrayList<>();
        String request;
        while ((request = requests.poll()) != null) {
            served.add(request);
        }
        return List.copyOf(served);
    }
}

record Book(String isbn, String title, String author, String genre, int rating)
        implements Comparable<Book> {
    Book {
        isbn = requireText(isbn, "ISBN");
        title = requireText(title, "Title");
        author = requireText(author, "Author");
        genre = requireText(genre, "Genre");
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
    }

    @Override
    public int compareTo(Book other) {
        int titleOrder = title.compareToIgnoreCase(other.title);
        return titleOrder != 0 ? titleOrder : isbn.compareToIgnoreCase(other.isbn);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.strip();
    }
}
