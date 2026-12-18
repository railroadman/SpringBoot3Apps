package demo.kafka;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    KafkaTemplate<String, Order> kafka;

    @MockitoBean
    OrderEventRepository repo;

    @Test
    void publishSendsToOrdersTopicKeyedByCustomer() throws Exception {
        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"o1\",\"customer\":\"alice\",\"amount\":12.5}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("sent"))
                .andExpect(jsonPath("$.orderId").value("o1"));

        ArgumentCaptor<Order> order = ArgumentCaptor.forClass(Order.class);
        verify(kafka).send(org.mockito.ArgumentMatchers.eq("orders"),
                org.mockito.ArgumentMatchers.eq("alice"), order.capture());
        org.assertj.core.api.Assertions.assertThat(order.getValue())
                .isEqualTo(new Order("o1", "alice", new BigDecimal("12.5")));
    }

    @Test
    void eventsReturnsRepositoryContent() throws Exception {
        OrderEvent e = new OrderEvent(new Order("o2", "bob", BigDecimal.TEN), 1, 7L);
        when(repo.findAll()).thenReturn(List.of(e));

        mvc.perform(get("/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value("o2"))
                .andExpect(jsonPath("$[0].customer").value("bob"))
                .andExpect(jsonPath("$[0].kafkaPartition").value(1))
                .andExpect(jsonPath("$[0].kafkaOffset").value(7));
    }
}
