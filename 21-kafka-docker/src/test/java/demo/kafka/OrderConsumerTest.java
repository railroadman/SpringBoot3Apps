package demo.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OrderConsumerTest {

    private final OrderEventRepository repo = mock(OrderEventRepository.class);
    private final OrderConsumer consumer = new OrderConsumer(repo);

    @Test
    void savesEventWithPartitionAndOffset() {
        var rec = new ConsumerRecord<>("orders", 2, 42L, "alice",
                new Order("o1", "alice", BigDecimal.ONE));

        consumer.onOrder(rec);

        ArgumentCaptor<OrderEvent> cap = ArgumentCaptor.forClass(OrderEvent.class);
        verify(repo).save(cap.capture());
        OrderEvent e = cap.getValue();
        assertThat(e.getOrderId()).isEqualTo("o1");
        assertThat(e.getCustomer()).isEqualTo("alice");
        assertThat(e.getAmount()).isEqualByComparingTo("1");
        assertThat(e.getKafkaPartition()).isEqualTo(2);
        assertThat(e.getKafkaOffset()).isEqualTo(42L);
    }

    @Test
    void failCustomerThrowsAndIsNotSaved() {
        var rec = new ConsumerRecord<>("orders", 0, 1L, "FAIL",
                new Order("o9", "FAIL", BigDecimal.ONE));

        assertThatThrownBy(() -> consumer.onOrder(rec))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("o9");
        verifyNoInteractions(repo);
    }

    @Test
    void deadLetterListenerOnlyLogs() {
        var rec = new ConsumerRecord<>("orders.DLT", 0, 1L, "fail",
                new Order("o9", "fail", BigDecimal.ONE));

        consumer.onDead(rec);

        verifyNoInteractions(repo);
    }
}
