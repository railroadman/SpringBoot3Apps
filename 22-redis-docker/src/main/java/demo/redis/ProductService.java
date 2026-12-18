package demo.redis;

import org.springframework.boot.CommandLineRunner;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    /** Slow on purpose (1s) so a cache hit is obvious. */
    @Cacheable(cacheNames = "products", key = "#id")
    public Product get(Long id) throws InterruptedException {
        Thread.sleep(1000);
        return repo.findById(id).orElse(null);
    }

    @CacheEvict(cacheNames = "products", key = "#id")
    public void evict(Long id) {
    }

    @Bean
    CommandLineRunner seed() {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Product(1L, "Keyboard", 49.9));
                repo.save(new Product(2L, "Mouse", 19.9));
                repo.save(new Product(3L, "Monitor", 199.0));
            }
        };
    }
}
