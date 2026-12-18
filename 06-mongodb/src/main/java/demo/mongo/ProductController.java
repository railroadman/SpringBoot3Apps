package demo.mongo;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository repo;
    private final MongoTemplate template;

    public ProductController(ProductRepository repo, MongoTemplate template) {
        this.repo = repo;
        this.template = template;
    }

    @GetMapping
    public List<Product> all() {
        return repo.findAll();
    }

    @PostMapping
    public Product create(@RequestBody Product p) {
        return repo.save(new Product(null, p.name(), p.category(), p.price(), p.tags()));
    }

    @GetMapping("/category/{category}")
    public List<Product> byCategory(@PathVariable String category) {
        return repo.findByCategoryOrderByPriceAsc(category);
    }

    @GetMapping("/range")
    public List<Product> range(@RequestParam double min, @RequestParam double max) {
        return repo.findInPriceRange(min, max);
    }

    @GetMapping("/tag/{tag}")
    public List<Product> byTag(@PathVariable String tag) {
        return repo.findByTagsContaining(tag);
    }

    // MongoTemplate: partial update of many documents (+percent price for a category)
    @PostMapping("/category/{category}/raise")
    public long raise(@PathVariable String category, @RequestParam double percent) {
        var q = Query.query(Criteria.where("category").is(category));
        var u = new Update().multiply("price", 1 + percent / 100);
        return template.updateMulti(q, u, Product.class).getModifiedCount();
    }

    // MongoTemplate: aggregation pipeline (group by category)
    @GetMapping("/stats")
    public List<CategoryStats> stats() {
        var agg = newAggregation(
                group("category").count().as("count").avg("price").as("avgPrice").max("price").as("maxPrice"),
                project("count", "avgPrice", "maxPrice").and("_id").as("category").andExclude("_id"),
                sort(org.springframework.data.domain.Sort.Direction.ASC, "category"));
        return template.aggregate(agg, Product.class, CategoryStats.class).getMappedResults();
    }
}
