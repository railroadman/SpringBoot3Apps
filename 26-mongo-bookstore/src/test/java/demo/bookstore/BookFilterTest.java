package demo.bookstore;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookFilterTest {

    private static BookFilter empty() {
        return new BookFilter(null, null, null, null, null, null, null, null, null, null, null, null);
    }

    @Test
    void emptyFilterMatchesAll() {
        assertThat(empty().toQuery().getQueryObject()).isEmpty();
    }

    @Test
    void combinesConditions() {
        var f = new BookFilter("dune", "mir", "asimov", List.of("sci-fi", "fantasy"), "Tor", "en",
                10.0, 50.0, 1950, 2000, 4.0, true);
        var q = f.toQuery().getQueryObject();
        assertThat(q).containsKey("$text").containsKey("$and");
        assertThat(q.get("$and")).asList().hasSize(9);
    }

    @Test
    void outOfStock() {
        var f = new BookFilter(null, null, null, null, null, null, null, null, null, null, null, false);
        assertThat(f.toQuery().getQueryObject().toJson()).contains("\"stock\": 0");
    }

    @Test
    void generatorIsDeterministicWithUniqueIsbns() {
        var a = DataSeeder.generate(1000);
        assertThat(a).hasSize(1000);
        assertThat(a.stream().map(BookRequest::isbn).distinct().count()).isEqualTo(1000);
        assertThat(DataSeeder.generate(1000)).isEqualTo(a);
    }
}
