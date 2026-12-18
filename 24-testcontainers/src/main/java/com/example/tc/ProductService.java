package com.example.tc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;
    private final String topic;

    public ProductService(ProductRepository repository, KafkaTemplate<String, String> kafka,
                          ObjectMapper mapper, @Value("${app.topic}") String topic) {
        this.repository = repository;
        this.kafka = kafka;
        this.mapper = mapper;
        this.topic = topic;
    }

    public Product create(Product product) {
        Product saved = repository.save(product);
        try {
            String json = mapper.writeValueAsString(
                    Map.of("id", saved.getId(), "name", saved.getName(), "price", saved.getPrice()));
            kafka.send(topic, String.valueOf(saved.getId()), json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        return saved;
    }

    @Cacheable(cacheNames = "products", key = "#id")
    public Product get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<Product> list() {
        return repository.findAll();
    }

    @CacheEvict(cacheNames = "products", key = "#id")
    public Product update(Long id, Product update) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        product.setName(update.getName());
        product.setPrice(update.getPrice());
        return repository.save(product);
    }

    @CacheEvict(cacheNames = "products", key = "#id")
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
