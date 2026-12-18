package demo.bookstore;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order place(@Valid @RequestBody OrderRequest req) {
        return service.place(req);
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable String id) {
        return service.get(id);
    }

    @GetMapping("/customer/{customer}")
    public List<Order> byCustomer(@PathVariable String customer) {
        return service.byCustomer(customer);
    }

    @PostMapping("/{id}/cancel")
    public Order cancel(@PathVariable String id) {
        return service.cancel(id);
    }
}
