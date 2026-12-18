package demo.jpa;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class JpaApp {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("data"));
        SpringApplication.run(JpaApp.class, args);
    }

    @Bean
    CommandLineRunner seed(ProductRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(new Product("Laptop", "electronics", new BigDecimal("1200.00"), 5, true));
            repo.save(new Product("Phone", "electronics", new BigDecimal("800.00"), 0, true));
            repo.save(new Product("Headphones", "electronics", new BigDecimal("150.00"), 20, true));
            repo.save(new Product("Novel", "books", new BigDecimal("15.50"), 100, true));
            repo.save(new Product("Textbook", "books", new BigDecimal("89.90"), 12, false));
            repo.save(new Product("Mug", "home", new BigDecimal("9.99"), 50, true));
        };
    }
}
