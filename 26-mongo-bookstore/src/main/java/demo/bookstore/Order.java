package demo.bookstore;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document("orders")
public record Order(
        @Id String id,
        @Indexed String customer,
        List<OrderItem> items,
        double total,
        Status status,
        Instant createdAt) {

    public enum Status { PLACED, CANCELLED }

    public record OrderItem(String bookId, String isbn, String title, int qty, double price) {
    }

    public Order withStatus(Status s) {
        return new Order(id, customer, items, total, s, createdAt);
    }
}
