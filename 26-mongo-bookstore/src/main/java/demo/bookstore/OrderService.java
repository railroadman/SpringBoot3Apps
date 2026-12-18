package demo.bookstore;

import demo.bookstore.Errors.ConflictException;
import demo.bookstore.Errors.NotFoundException;
import demo.bookstore.Order.OrderItem;
import demo.bookstore.Order.Status;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final BookService books;

    public OrderService(OrderRepository orders, BookService books) {
        this.orders = orders;
        this.books = books;
    }

    /** Standalone Mongo has no transactions: stock is decremented atomically per book and compensated on failure. */
    public Order place(OrderRequest req) {
        List<OrderItem> done = new ArrayList<>();
        try {
            for (var line : req.items()) {
                Book b = books.adjustStock(line.bookId(), -line.qty());
                done.add(new OrderItem(b.id(), b.isbn(), b.title(), line.qty(), b.price()));
            }
        } catch (RuntimeException e) {
            done.forEach(i -> books.adjustStock(i.bookId(), i.qty()));
            throw e;
        }
        double total = done.stream().mapToDouble(i -> i.price() * i.qty()).sum();
        return orders.insert(new Order(null, req.customer(), done, total, Status.PLACED, Instant.now()));
    }

    public Order get(String id) {
        return orders.findById(id).orElseThrow(() -> new NotFoundException("Order " + id));
    }

    public List<Order> byCustomer(String customer) {
        return orders.findByCustomerOrderByCreatedAtDesc(customer);
    }

    public Order cancel(String id) {
        Order o = get(id);
        if (o.status() == Status.CANCELLED) throw new ConflictException("Order already cancelled");
        o.items().forEach(i -> books.adjustStock(i.bookId(), i.qty()));
        return orders.save(o.withStatus(Status.CANCELLED));
    }
}
