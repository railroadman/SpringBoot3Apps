package demo.jpa;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Product> all() { return repo.findAll(); }

    // derived
    @GetMapping("/category/{c}")
    public List<Product> byCategory(@PathVariable String c) { return repo.findByCategoryIgnoreCase(c); }

    @GetMapping("/price-range")
    public List<Product> priceRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max) {
        return repo.findByPriceBetweenAndActiveTrueOrderByPriceAsc(min, max);
    }

    @GetMapping("/search")
    public Page<Product> search(@RequestParam String q, @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "3") int size) {
        return repo.findByNameContainingIgnoreCase(q, PageRequest.of(page, size, Sort.by("name")));
    }

    // @Query
    @GetMapping("/in-stock")
    public List<Product> inStock(@RequestParam(defaultValue = "0") int min) { return repo.inStockMoreThan(min); }

    @GetMapping("/out-of-stock")
    public List<Product> outOfStock() { return repo.outOfStockNative(); }

    // Specifications
    @GetMapping("/filter")
    public List<Product> filter(@RequestParam(required = false) String category,
                                @RequestParam(required = false) BigDecimal minPrice,
                                @RequestParam(required = false) BigDecimal maxPrice,
                                @RequestParam(required = false) Boolean inStock) {
        Specification<Product> spec = Specification.allOf(ProductSpecs.category(category),
                ProductSpecs.minPrice(minPrice), ProductSpecs.maxPrice(maxPrice), ProductSpecs.inStock(inStock));
        return repo.findAll(spec);
    }

    // Projections
    @GetMapping("/summary/{category}")
    public List<ProductSummary> summary(@PathVariable String category) {
        return repo.findSummaryByCategory(category);
    }

    @GetMapping("/dto")
    public List<ProductDto> dto() { return repo.activeAsDto(); }
}
