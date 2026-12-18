package com.example.caching;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

// Slice test: only JPA + repositories. Uses the real SQLite file from test application.properties.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryTest {

    @Autowired
    ProductRepository repository;

    @Test
    void savesAndFindsById() {
        Product saved = repository.save(new Product("Laptop", 999.0));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).get()
            .extracting(Product::getName).isEqualTo("Laptop");
    }

    @Test
    void findsByNameIgnoringCase() {
        repository.save(new Product("Gaming Mouse", 25.0));
        repository.save(new Product("Keyboard", 40.0));

        assertThat(repository.findByNameContainingIgnoreCase("MOUSE"))
            .extracting(Product::getName).containsExactly("Gaming Mouse");
    }

    @Test
    void deletesProduct() {
        Product saved = repository.save(new Product("Temp", 1.0));

        repository.deleteById(saved.getId());

        assertThat(repository.existsById(saved.getId())).isFalse();
    }
}