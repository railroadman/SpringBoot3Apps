package com.example.jpa;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String category;

    private BigDecimal price;

    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = updatedAt = Instant.now();
        System.out.println("[callback] @PrePersist " + name);
    }

    @PostPersist
    void postPersist() {
        System.out.println("[callback] @PostPersist id=" + id);
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
        System.out.println("[callback] @PreUpdate id=" + id);
    }

    @PostUpdate
    void postUpdate() {
        System.out.println("[callback] @PostUpdate id=" + id);
    }

    @PreRemove
    void preRemove() {
        System.out.println("[callback] @PreRemove id=" + id);
    }

    @PostRemove
    void postRemove() {
        System.out.println("[callback] @PostRemove id=" + id);
    }

    @PostLoad
    void postLoad() {
        System.out.println("[callback] @PostLoad id=" + id);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
