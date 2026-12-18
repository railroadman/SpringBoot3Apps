package demo.paging;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/products")
public class ProductController {

    public record ProductRequest(String name, BigDecimal price) {}

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    // ?page=0&size=5&sort=price,desc&sort=name,asc&q=prod
    @GetMapping
    Page<Product> page(@RequestParam(defaultValue = "") String q,
                       @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return repo.findByNameContainingIgnoreCase(q, pageable);
    }

    @GetMapping("/slice")
    Slice<Product> slice(@RequestParam(defaultValue = "") String q,
                         @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return repo.findSliceByNameContainingIgnoreCase(q, pageable);
    }

    @PostMapping
    Product create(@RequestBody ProductRequest r) {
        return repo.save(new Product(r.name(), r.price()));
    }

    @PutMapping("/{id}")
    Product update(@PathVariable Long id, @RequestBody ProductRequest r) {
        Product p = repo.findById(id).orElseThrow();
        p.setName(r.name());
        p.setPrice(r.price());
        return repo.saveAndFlush(p);
    }
}
