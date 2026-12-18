package com.example.caching;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    public static final String CACHE = "products";

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Cacheable(value = CACHE, key = "#id")
    public Product get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<Product> list() {
        return repository.findAll();
    }

    public Product create(Product product) {
        product.setId(null);
        return repository.save(product);
    }

    @CachePut(value = CACHE, key = "#id")
    public Product update(Long id, Product product) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        product.setId(id);
        return repository.save(product);
    }

    @CacheEvict(value = CACHE, key = "#id")
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @CacheEvict(value = CACHE, allEntries = true)
    public void evictAll() {
    }
}