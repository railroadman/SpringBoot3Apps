package demo.bookstore;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends MongoRepository<Book, String> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    Page<Book> findByAuthorsContainingIgnoreCase(String author, Pageable pageable);

    List<Book> findTop10ByOrderByRatingDescYearDesc();

    List<Book> findByStockLessThanOrderByStockAsc(int threshold);

    @Query("{ 'year': { $gte: ?0, $lte: ?1 } }")
    List<Book> findPublishedBetween(int from, int to);
}
