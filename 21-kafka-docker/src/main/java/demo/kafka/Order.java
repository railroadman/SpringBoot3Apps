package demo.kafka;

import java.math.BigDecimal;

public record Order(String orderId, String customer, BigDecimal amount) {
}
