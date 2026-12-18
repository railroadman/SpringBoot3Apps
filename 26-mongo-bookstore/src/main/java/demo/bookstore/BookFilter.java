package demo.bookstore;

import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Optional search parameters; every non-empty field is ANDed. */
public record BookFilter(
        String q,           // full-text search (title + description)
        String title,       // case-insensitive substring
        String author,      // case-insensitive substring of any author
        List<String> genre, // any of
        String publisher,
        String language,
        Double minPrice,
        Double maxPrice,
        Integer minYear,
        Integer maxYear,
        Double minRating,
        Boolean inStock) {

    public Query toQuery() {
        Query query = new Query();
        if (has(q)) {
            query.addCriteria(TextCriteria.forDefaultLanguage().matchingAny(q.trim().split("\\s+")));
        }
        List<Criteria> all = new ArrayList<>();
        if (has(title)) all.add(Criteria.where("title").regex(contains(title)));
        if (has(author)) all.add(Criteria.where("authors").regex(contains(author)));
        if (genre != null && !genre.isEmpty()) all.add(Criteria.where("genres").in(genre));
        if (has(publisher)) all.add(Criteria.where("publisher").is(publisher));
        if (has(language)) all.add(Criteria.where("language").is(language));
        range("price", minPrice, maxPrice, all);
        range("year", minYear, maxYear, all);
        if (minRating != null) all.add(Criteria.where("rating").gte(minRating));
        if (inStock != null) all.add(inStock ? Criteria.where("stock").gt(0) : Criteria.where("stock").is(0));
        if (!all.isEmpty()) query.addCriteria(new Criteria().andOperator(all));
        return query;
    }

    private static void range(String field, Number min, Number max, List<Criteria> out) {
        if (min == null && max == null) return;
        Criteria c = Criteria.where(field);
        if (min != null) c = c.gte(min);
        if (max != null) c = c.lte(max);
        out.add(c);
    }

    private static boolean has(String s) {
        return s != null && !s.isBlank();
    }

    private static Pattern contains(String s) {
        return Pattern.compile(Pattern.quote(s.trim()), Pattern.CASE_INSENSITIVE);
    }
}
