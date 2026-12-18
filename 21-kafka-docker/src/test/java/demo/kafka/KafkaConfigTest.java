package demo.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;

class KafkaConfigTest {

    private final KafkaConfig config = new KafkaConfig();

    @Test
    void topicsHaveExpectedNamesAndPartitions() {
        NewTopic orders = config.ordersTopic();
        NewTopic dlt = config.ordersDltTopic();

        assertThat(orders.name()).isEqualTo("orders");
        assertThat(orders.numPartitions()).isEqualTo(3);
        assertThat(orders.replicationFactor()).isEqualTo((short) 1);
        assertThat(dlt.name()).isEqualTo("orders.DLT");
        assertThat(dlt.numPartitions()).isEqualTo(3);
    }

    @SuppressWarnings("unchecked")
    @Test
    void errorHandlerIsCreated() {
        DefaultErrorHandler handler = config.errorHandler(mock(KafkaTemplate.class));
        assertThat(handler).isNotNull();
    }
}
