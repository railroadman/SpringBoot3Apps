package com.example.jpa;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public Product create(@RequestBody Product p) {
        return service.create(p);
    }

    @GetMapping
    public List<Product> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        return ResponseEntity.ofNullable(service.find(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product p) {
        return ResponseEntity.ofNullable(service.update(id, p));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/search")
    public List<Product> search(@RequestParam String category, @RequestParam(defaultValue = "0") BigDecimal minPrice) {
        return service.search(category, minPrice);
    }

    @GetMapping("/stats")
    public List<Map<String, Object>> stats() {
        return service.statsByCategory().stream()
                .map(r -> Map.of("category", String.valueOf(r[0]), "count", r[1], "avgPrice", r[2]))
                .toList();
    }

    @PostMapping("/raise")
    public Map<String, Integer> raise(@RequestParam String category, @RequestParam BigDecimal percent) {
        return Map.of("updated", service.raisePrices(category, percent));
    }
}
