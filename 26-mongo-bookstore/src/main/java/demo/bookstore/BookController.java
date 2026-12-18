package demo.bookstore;

import demo.bookstore.Stats.AuthorStats;
import demo.bookstore.Stats.GenreStats;
import demo.bookstore.Stats.ImportResult;
import demo.bookstore.Stats.PriceBucket;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    /** Filter + full-text + pagination + sort: ?q=&title=&author=&genre=a&genre=b&minPrice=&maxPrice=&minYear=&maxYear=&minRating=&inStock=&page=&size=&sort=price,desc */
    @GetMapping
    public Page<Book> search(BookFilter filter, @PageableDefault(size = 20, sort = "title") Pageable pageable) {
        return service.search(filter, pageable);
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable String id) {
        return service.get(id);
    }

    @GetMapping("/isbn/{isbn}")
    public Book byIsbn(@PathVariable String isbn) {
        return service.getByIsbn(isbn);
    }

    @GetMapping("/author/{author}")
    public Page<Book> byAuthor(@PathVariable String author, @PageableDefault(size = 20, sort = "year") Pageable pageable) {
        return service.byAuthor(author, pageable);
    }

    @GetMapping("/top-rated")
    public List<Book> topRated() {
        return service.topRated();
    }

    @GetMapping("/low-stock")
    public List<Book> lowStock(@RequestParam(defaultValue = "5") int threshold) {
        return service.lowStock(threshold);
    }

    @GetMapping("/published")
    public List<Book> published(@RequestParam int from, @RequestParam int to) {
        return service.publishedBetween(from, to);
    }

    @GetMapping("/genres")
    public List<String> genres() {
        return service.genres();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody BookRequest req) {
        return service.create(req);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public int bulk(@RequestBody List<@Valid BookRequest> req) {
        return service.bulkInsert(req);
    }

    @PostMapping("/import")
    public ImportResult importBooks(@RequestBody List<@Valid BookRequest> req) {
        return service.importBooks(req);
    }

    @PutMapping("/{id}")
    public Book update(@PathVariable String id, @Valid @RequestBody BookRequest req) {
        return service.update(id, req);
    }

    @PatchMapping("/{id}/stock")
    public Book stock(@PathVariable String id, @RequestParam int delta) {
        return service.adjustStock(id, delta);
    }

    @PostMapping("/genre/{genre}/raise")
    public long raise(@PathVariable String genre, @RequestParam double percent) {
        return service.raisePrice(genre, percent);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }

    @GetMapping("/stats/genres")
    public List<GenreStats> genreStats() {
        return service.genreStats();
    }

    @GetMapping("/stats/authors")
    public List<AuthorStats> authorStats(@RequestParam(defaultValue = "10") int limit) {
        return service.topAuthors(limit);
    }

    @GetMapping("/stats/price-buckets")
    public List<PriceBucket> priceBuckets() {
        return service.priceBuckets();
    }
}
