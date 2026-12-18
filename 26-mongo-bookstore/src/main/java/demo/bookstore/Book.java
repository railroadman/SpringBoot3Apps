package demo.bookstore;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document("books")
public record Book(
        @Id String id,
        @Indexed(unique = true) String isbn,
        @TextIndexed(weight = 3) String title,
        @Indexed List<String> authors,
        @Indexed List<String> genres,
        String publisher,
        @Indexed int year,
        int pages,
        @Indexed double price,
        int stock,
        @Indexed double rating,
        String language,
        @TextIndexed String description,
        Instant createdAt) {

    public static Book from(BookRequest r) {
        return new Book(null, r.isbn(), r.title(), r.authors(), r.genres(), r.publisher(), r.year(),
                r.pages(), r.price(), r.stock(), r.rating(), r.language(), r.description(), Instant.now());
    }

    public Book withIdAndCreatedAt(String id, Instant createdAt) {
        return new Book(id, isbn, title, authors, genres, publisher, year, pages, price, stock, rating,
                language, description, createdAt);
    }
}
