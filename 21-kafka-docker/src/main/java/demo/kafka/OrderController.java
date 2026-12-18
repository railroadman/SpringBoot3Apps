package demo.kafka;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final KafkaTemplate<String, Order> kafka;
    private final OrderEventRepository repo;

    public OrderController(KafkaTemplate<String, Order> kafka, OrderEventRepository repo) {
        this.kafka = kafka;
        this.repo = repo;
    }

    // key = customer -> all orders of one customer land in the same partition (ordered)
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.ACCEPTED)
    Map<String, String> publish(@RequestBody Order order) {
        kafka.send(KafkaConfig.TOPIC, order.customer(), order);
        return Map.of("status", "sent", "orderId", order.orderId());
    }

    @GetMapping("/events")
    List<OrderEvent> events() {
        return repo.findAll();
    }
}
