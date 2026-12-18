package demo.jpa;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecs {

    private ProductSpecs() {}

    public static Specification<Product> category(String c) {
        return (root, q, cb) -> c == null ? null : cb.equal(cb.lower(root.get("category")), c.toLowerCase());
    }

    public static Specification<Product> minPrice(BigDecimal v) {
        return (root, q, cb) -> v == null ? null : cb.greaterThanOrEqualTo(root.get("price"), v);
    }

    public static Specification<Product> maxPrice(BigDecimal v) {
        return (root, q, cb) -> v == null ? null : cb.lessThanOrEqualTo(root.get("price"), v);
    }

    public static Specification<Product> inStock(Boolean v) {
        return (root, q, cb) -> v == null || !v ? null : cb.greaterThan(root.get("stock"), 0);
    }
}
