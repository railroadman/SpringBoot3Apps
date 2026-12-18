package demo.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document("products")
public record Product(
        @Id String id,
        String name,
        @Indexed String category,
        double price,
        List<String> tags) {
}
