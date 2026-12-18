package demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import demo.Records.Audit;
import demo.Records.Order;
import demo.Records.OrderCreated;
import demo.Repos.AuditRepo;
import demo.Repos.OrderRepo;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepo orders;
    @Mock AuditRepo audit;
    @Mock ApplicationEventPublisher publisher;

    @Test
    void createPublishesEvent() {
        when(orders.save(any(Order.class))).thenAnswer(i -> { Order o = i.getArgument(0); o.id = 5L; return o; });
        Order o = new OrderService(orders, audit, publisher).create("book", false);
        assertThat(o.item).isEqualTo("book");
        verify(publisher).publishEvent(new OrderCreated(5L, "book"));
    }

    @Test
    void createFailThrows() {
        OrderService s = new OrderService(orders, audit, publisher);
        assertThatThrownBy(() -> s.create("x", true)).isInstanceOf(IllegalStateException.class);
        verify(publisher).publishEvent(any(OrderCreated.class));
    }

    @Test
    void listenersWriteAudit() {
        OrderService s = new OrderService(orders, audit, publisher);
        s.onCreated(new OrderCreated(1L, "a"));
        s.afterCommit(new OrderCreated(1L, "a"));
        ArgumentCaptor<Audit> c = ArgumentCaptor.forClass(Audit.class);
        verify(audit, org.mockito.Mockito.times(2)).save(c.capture());
        assertThat(c.getAllValues()).extracting(a -> a.kind).containsExactly("EVENT_SYNC", "AFTER_COMMIT");
        assertThat(c.getAllValues().get(1).detail).isEqualTo("order 1 committed: a");
    }
}
