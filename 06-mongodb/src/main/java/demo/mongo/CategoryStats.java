package demo.mongo;

public record CategoryStats(String category, long count, double avgPrice, double maxPrice) {
}
