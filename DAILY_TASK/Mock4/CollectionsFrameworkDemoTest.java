package Mock4;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class CollectionsFrameworkDemoTest {
    public static void main(String[] args) {
        verifyComparableAndComparator();
        verifySetAndMapOperations();
        verifyIteratorAndQueueOperations();
        System.out.println("Collections framework checks passed.");
    }

    private static void verifyComparableAndComparator() {
        List<Book> books = CollectionsFrameworkDemo.sampleBooks();
        check(CollectionsFrameworkDemo.sortedByTitle(books).get(0).title().equals("Clean Code"),
                "Natural order should sort books by title");
        check(CollectionsFrameworkDemo.sortedByAuthor(books).get(0).author().equals("Frank Herbert"),
                "Comparator should sort books by author");
    }

    private static void verifySetAndMapOperations() {
        List<Book> books = CollectionsFrameworkDemo.sampleBooks();
        Set<String> genres = CollectionsFrameworkDemo.uniqueGenres(books);
        check(genres.size() == 3 && genres.contains("Software"),
                "Set should retain unique genres");
        check(CollectionsFrameworkDemo.indexByIsbn(books).get("ISBN-102")
                        .title().equals("Effective Java"),
                "HashMap index should find a book by ISBN");

        Map<String, Integer> sortedCounts =
                CollectionsFrameworkDemo.genreCountsWithTreeMap(books);
        check(sortedCounts.keySet().iterator().next().equals("Fantasy")
                        && sortedCounts.get("Science Fiction") == 2,
                "TreeMap should keep genre keys sorted and count duplicates");
        check(CollectionsFrameworkDemo.genreCountsWithHashMap(books)
                        .get("Software") == 2,
                "HashMap should count genres without relying on key order");
    }

    private static void verifyIteratorAndQueueOperations() {
        List<Book> remaining = CollectionsFrameworkDemo.removeLowRated(
                CollectionsFrameworkDemo.sampleBooks(), 3);
        check(remaining.size() == 4
                        && remaining.stream().noneMatch(book -> book.rating() < 3),
                "Iterator removal should filter low-rated books");

        Queue<String> requests = new ArrayDeque<>(List.of("Avery", "Blake", "Casey"));
        check(CollectionsFrameworkDemo.serveQueue(requests)
                        .equals(List.of("Avery", "Blake", "Casey"))
                        && requests.isEmpty(),
                "Queue should serve requests in FIFO order");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
