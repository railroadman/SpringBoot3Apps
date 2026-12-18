package com.example.jpa;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    record BookView(String title, String author, List<String> tags) {}
    record Result(long sqlStatements, List<BookView> books) {}

    private final BookRepository repo;
    private final Statistics stats;

    BookController(BookRepository repo, EntityManagerFactory emf) {
        this.repo = repo;
        this.stats = emf.unwrap(SessionFactory.class).getStatistics();
    }

    /** N+1: 1 query for books + 1 per book (author) + 1 per book (tags). */
    @GetMapping("/n-plus-one")
    @Transactional(readOnly = true)
    public Result nPlusOne() {
        return run(repo.findAllLazy());
    }

    /** Fixed with @EntityGraph: 1 query. */
    @GetMapping("/entity-graph")
    @Transactional(readOnly = true)
    public Result entityGraph() {
        return run(repo.findAllWithGraph());
    }

    private Result run(List<Book> books) {
        // statements counted from here include lazy loads triggered by mapping
        long before = stats.getPrepareStatementCount();
        List<BookView> views = books.stream()
                .map(b -> new BookView(b.title, b.author.name,
                        b.tags.stream().map(t -> t.name).sorted().toList()))
                .toList();
        long lazy = stats.getPrepareStatementCount() - before;
        return new Result(lazy + 1, views); // +1 = the initial select
    }
}
