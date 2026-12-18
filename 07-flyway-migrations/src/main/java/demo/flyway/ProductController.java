package demo.flyway;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProductController {

    private final ProductRepository repo;
    private final JdbcTemplate jdbc;

    public ProductController(ProductRepository repo, JdbcTemplate jdbc) {
        this.repo = repo;
        this.jdbc = jdbc;
    }

    @GetMapping("/products")
    List<Product> all() {
        return repo.findAll();
    }

    @PostMapping("/products")
    Product create(@RequestBody Product p) {
        return repo.save(p);
    }

    /** Flyway history table: shows which migrations were applied. */
    @GetMapping("/migrations")
    List<Map<String, Object>> migrations() {
        return jdbc.queryForList(
            "SELECT installed_rank, version, description, success FROM flyway_schema_history ORDER BY installed_rank");
    }
}
