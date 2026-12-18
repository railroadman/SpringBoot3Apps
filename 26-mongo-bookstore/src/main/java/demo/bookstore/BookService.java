package demo.bookstore;

import demo.bookstore.Errors.ConflictException;
import demo.bookstore.Errors.NotFoundException;
import demo.bookstore.Stats.AuthorStats;
import demo.bookstore.Stats.GenreStats;
import demo.bookstore.Stats.ImportResult;
import demo.bookstore.Stats.PriceBucket;
import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.BulkOperations.BulkMode;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class BookService {

    private final BookRepository repo;
    private final MongoTemplate template;

    public BookService(BookRepository repo, MongoTemplate template) {
        this.repo = repo;
        this.template = template;
    }

    // ---- read ----

    public Page<Book> search(BookFilter filter, Pageable pageable) {
        Query query = filter.toQuery();
        long total = template.count(Query.of(query).limit(-1).skip(-1), Book.class);
        List<Book> content = template.find(Query.of(query).with(pageable), Book.class);
        return new PageImpl<>(content, pageable, total);
    }

    public Book get(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Book " + id));
    }

    public Book getByIsbn(String isbn) {
        return repo.findByIsbn(isbn).orElseThrow(() -> new NotFoundException("Book isbn " + isbn));
    }

    public Page<Book> byAuthor(String author, Pageable pageable) {
        return repo.findByAuthorsContainingIgnoreCase(author, pageable);
    }

    public List<Book> topRated() {
        return repo.findTop10ByOrderByRatingDescYearDesc();
    }

    public List<Book> lowStock(int threshold) {
        return repo.findByStockLessThanOrderByStockAsc(threshold);
    }

    public List<Book> publishedBetween(int from, int to) {
        return repo.findPublishedBetween(from, to);
    }

    public List<String> genres() {
        return template.findDistinct(new Query(), "genres", Book.class, String.class).stream().sorted().toList();
    }

    // ---- write ----

    public Book create(BookRequest r) {
        return repo.insert(Book.from(r));
    }

    public Book update(String id, BookRequest r) {
        Book old = get(id);
        return repo.save(Book.from(r).withIdAndCreatedAt(id, old.createdAt()));
    }

    public void delete(String id) {
        if (!repo.existsById(id)) throw new NotFoundException("Book " + id);
        repo.deleteById(id);
    }

    /** One insertMany round-trip. Fails on a duplicate ISBN (earlier documents of the batch stay inserted). */
    public int bulkInsert(List<BookRequest> requests) {
        List<Book> books = requests.stream().map(Book::from).toList();
        return template.insert(books, Book.class).size();
    }

    /** Unordered bulk upsert keyed by ISBN: insert new books, overwrite existing ones. */
    public ImportResult importBooks(List<BookRequest> requests) {
        if (requests.isEmpty()) return new ImportResult(0, 0);
        BulkOperations ops = template.bulkOps(BulkMode.UNORDERED, Book.class);
        Instant now = Instant.now();
        for (BookRequest r : requests) {
            Document doc = new Document();
            template.getConverter().write(Book.from(r), doc);
            Update update = Update.fromDocument(doc, "_id", "createdAt").setOnInsert("createdAt", now);
            ops.upsert(Query.query(Criteria.where("isbn").is(r.isbn())), update);
        }
        var res = ops.execute();
        return new ImportResult(res.getUpserts().size(), res.getModifiedCount());
    }

    /** Atomic stock change; a decrease only succeeds when enough copies are left. */
    public Book adjustStock(String id, int delta) {
        Query q = Query.query(Criteria.where("id").is(id));
        if (delta < 0) q.addCriteria(Criteria.where("stock").gte(-delta));
        Book updated = template.findAndModify(q, new Update().inc("stock", delta),
                FindAndModifyOptions.options().returnNew(true), Book.class);
        if (updated != null) return updated;
        if (!repo.existsById(id)) throw new NotFoundException("Book " + id);
        throw new ConflictException("Not enough stock for book " + id);
    }

    public long raisePrice(String genre, double percent) {
        Query q = Query.query(Criteria.where("genres").is(genre));
        return template.updateMulti(q, new Update().multiply("price", 1 + percent / 100), Book.class)
                .getModifiedCount();
    }

    // ---- aggregations ----

    public List<GenreStats> genreStats() {
        var agg = newAggregation(
                unwind("genres"),
                group("genres").count().as("books").avg("price").as("avgPrice").sum("stock").as("totalStock"),
                project("books", "avgPrice", "totalStock").and("_id").as("genre").andExclude("_id"),
                sort(Sort.Direction.ASC, "genre"));
        return template.aggregate(agg, Book.class, GenreStats.class).getMappedResults();
    }

    public List<AuthorStats> topAuthors(int limit) {
        var agg = newAggregation(
                unwind("authors"),
                group("authors").count().as("books").avg("rating").as("avgRating"),
                project("books", "avgRating").and("_id").as("author").andExclude("_id"),
                sort(Sort.by(Sort.Order.desc("books"), Sort.Order.desc("avgRating"))),
                limit(limit));
        return template.aggregate(agg, Book.class, AuthorStats.class).getMappedResults();
    }

    public List<PriceBucket> priceBuckets() {
        var agg = newAggregation(
                bucket("price").withBoundaries(0, 10, 20, 30, 50, 100).withDefaultBucket("100+")
                        .andOutputCount().as("count"));
        return template.aggregate(agg, Book.class, PriceBucket.class).getMappedResults();
    }
}
