package demo.jpa;

import java.math.BigDecimal;

/** Class-based (DTO) projection, used via constructor expression in JPQL. */
public record ProductDto(String name, String category, BigDecimal price) {}
