package demo.bookstore;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Tops up to 1000 deterministic books (upsert by ISBN). */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final String[] AUTHORS = {"Isaac Asimov", "Ursula K. Le Guin", "Frank Herbert", "Stanislaw Lem",
            "Terry Pratchett", "Agatha Christie", "Stephen King", "Leo Tolstoy", "Fyodor Dostoevsky",
            "Jane Austen", "Neal Stephenson", "Arkady Strugatsky"};
    private static final String[] GENRES = {"sci-fi", "fantasy", "detective", "horror", "classic", "romance", "history"};
    private static final String[] PUBLISHERS = {"Penguin", "Vintage", "Tor", "Orbit", "Eksmo"};
    private static final String[] LANGS = {"en", "ru", "de"};
    private static final String[] WORDS = {"Foundation", "Dune", "Solaris", "Robots", "Empire", "Shadow", "Mirror",
            "Winter", "Garden", "Machine", "Memory", "Voyage", "Crown", "Storm", "Silence", "Archive"};

    private static final int SIZE = 1000;

    private final BookService service;
    private final BookRepository repo;

    public DataSeeder(BookService service, BookRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() >= SIZE) return;
        service.importBooks(generate(SIZE));
    }

    static List<BookRequest> generate(int n) {
        Random rnd = new Random(42);
        List<BookRequest> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String g1 = GENRES[rnd.nextInt(GENRES.length)];
            List<String> genres = rnd.nextBoolean() ? List.of(g1) : List.of(g1, GENRES[rnd.nextInt(GENRES.length)]);
            List<String> authors = rnd.nextInt(10) == 0
                    ? List.of(AUTHORS[rnd.nextInt(AUTHORS.length)], AUTHORS[rnd.nextInt(AUTHORS.length)])
                    : List.of(AUTHORS[rnd.nextInt(AUTHORS.length)]);
            String title = WORDS[rnd.nextInt(WORDS.length)] + " of the " + WORDS[rnd.nextInt(WORDS.length)] + " #" + i;
            out.add(new BookRequest(
                    String.format("978-0-%07d-%d", i, i % 10),
                    title,
                    authors,
                    genres,
                    PUBLISHERS[rnd.nextInt(PUBLISHERS.length)],
                    1900 + rnd.nextInt(125),
                    100 + rnd.nextInt(900),
                    Math.round((5 + rnd.nextDouble() * 70) * 100) / 100.0,
                    rnd.nextInt(40),
                    Math.round((1 + rnd.nextDouble() * 4) * 10) / 10.0,
                    LANGS[rnd.nextInt(LANGS.length)],
                    "A " + g1 + " story about " + WORDS[rnd.nextInt(WORDS.length)].toLowerCase() + " and "
                            + WORDS[rnd.nextInt(WORDS.length)].toLowerCase()));
        }
        return out;
    }
}
