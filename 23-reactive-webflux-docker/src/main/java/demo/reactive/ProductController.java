package demo.reactive;

import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/products")
    Flux<Product> all(@RequestParam(required = false) String name) {
        return name == null ? repository.findAll() : repository.findByNameContainingIgnoreCase(name);
    }

    @GetMapping("/products/{id}")
    Mono<Product> one(@PathVariable Long id) {
        return repository.findById(id).switchIfEmpty(Mono.error(new ProductNotFoundException(id)));
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    Mono<Product> create(@RequestBody Product p) {
        if (p.price() == null || p.price().signum() < 0) {
            return Mono.error(new IllegalArgumentException("price must be >= 0"));
        }
        return repository.save(new Product(null, p.name(), p.price()));
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    Mono<Void> delete(@PathVariable Long id) {
        return repository.deleteById(id);
    }

    /** SSE: one event per second, forever (until the client disconnects). */
    @GetMapping(value = "/stream/ticks", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> ticks() {
        return Flux.interval(Duration.ofSeconds(1)).map(i -> "tick-" + i);
    }

    /** SSE: products emitted one by one, 500 ms apart. */
    @GetMapping(value = "/stream/products", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<Product> streamProducts() {
        return repository.findAll().delayElements(Duration.ofMillis(500));
    }
}
