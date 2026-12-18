package demo.jpa;

import java.math.BigDecimal;

/** Interface-based projection (only name + price are selected). */
public interface ProductSummary {
    String getName();
    BigDecimal getPrice();
}
