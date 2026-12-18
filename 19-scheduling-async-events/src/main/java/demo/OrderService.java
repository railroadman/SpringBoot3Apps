package demo;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import demo.Records.Audit;
import demo.Records.Order;
import demo.Records.OrderCreated;
import demo.Repos.AuditRepo;
import demo.Repos.OrderRepo;

@Service
public class OrderService {
    private final OrderRepo orders;
    private final AuditRepo audit;
    private final ApplicationEventPublisher publisher;

    public OrderService(OrderRepo orders, AuditRepo audit, ApplicationEventPublisher publisher) {
        this.orders = orders;
        this.audit = audit;
        this.publisher = publisher;
    }

    @Transactional
    public Order create(String item, boolean fail) {
        Order o = new Order();
        o.item = item;
        orders.save(o);
        publisher.publishEvent(new OrderCreated(o.id, item));
        if (fail) throw new IllegalStateException("rollback requested");
        return o;
    }

    /** Plain listener: runs immediately, inside the publisher's transaction/thread. */
    @EventListener
    public void onCreated(OrderCreated e) {
        log("EVENT_SYNC", "order " + e.orderId() + " published (not yet committed)");
    }

    /** Runs only if the transaction committed; @Async keeps it off the caller thread and outside the tx. */
    @Async("jobExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void afterCommit(OrderCreated e) {
        log("AFTER_COMMIT", "order " + e.orderId() + " committed: " + e.item());
    }

    private void log(String kind, String detail) {
        Audit a = new Audit();
        a.kind = kind;
        a.detail = detail;
        a.thread = Thread.currentThread().getName();
        audit.save(a);
    }
}
