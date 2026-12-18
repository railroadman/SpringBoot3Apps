package demo.bookstore;

public final class Stats {

    private Stats() {
    }

    public record GenreStats(String genre, long books, double avgPrice, long totalStock) {
    }

    public record AuthorStats(String author, long books, double avgRating) {
    }

    /** id = lower bound of the bucket, or "100+" for the default bucket. */
    public record PriceBucket(Object id, long count) {
    }

    public record ImportResult(int inserted, int updated) {
    }
}
