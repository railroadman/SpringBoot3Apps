package demo.mongo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class MongoApp {

    public static void main(String[] args) {
        SpringApplication.run(MongoApp.class, args);
    }

    @Bean
    CommandLineRunner seed(ProductRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.saveAll(List.of(
                    new Product(null, "Laptop", "electronics", 1200.0, List.of("work", "portable")),
                    new Product(null, "Phone", "electronics", 800.0, List.of("portable")),
                    new Product(null, "Desk", "furniture", 300.0, List.of("work")),
                    new Product(null, "Chair", "furniture", 150.0, List.of("work", "comfort"))));
        };
    }
}
