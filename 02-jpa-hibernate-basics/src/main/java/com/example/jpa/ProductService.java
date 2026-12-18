package com.example.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductService {

    @PersistenceContext
    private EntityManager em;

    public Product create(Product p) {
        em.persist(p);              // transient -> managed, INSERT on flush
        return p;
    }

    public Product find(Long id) {
        return em.find(Product.class, id);
    }

    public Product update(Long id, Product in) {
        Product p = em.find(Product.class, id);
        if (p == null) return null;
        p.setName(in.getName());    // dirty checking: no explicit save needed
        p.setCategory(in.getCategory());
        p.setPrice(in.getPrice());
        return p;
    }

    public boolean delete(Long id) {
        Product p = em.find(Product.class, id);
        if (p == null) return false;
        em.remove(p);
        return true;
    }

    public List<Product> findAll() {
        return em.createQuery("select p from Product p order by p.id", Product.class).getResultList();
    }

    public List<Product> search(String category, BigDecimal minPrice) {
        return em.createQuery(
                        "select p from Product p where p.category = :category and p.price >= :min order by p.price desc",
                        Product.class)
                .setParameter("category", category)
                .setParameter("min", minPrice)
                .getResultList();
    }

    public List<Object[]> statsByCategory() {
        return em.createQuery(
                        "select p.category, count(p), avg(p.price) from Product p group by p.category",
                        Object[].class)
                .getResultList();
    }

    public int raisePrices(String category, BigDecimal percent) {
        return em.createQuery(
                        "update Product p set p.price = p.price * :f where p.category = :category")
                .setParameter("f", BigDecimal.ONE.add(percent.movePointLeft(2)))
                .setParameter("category", category)
                .executeUpdate();   // bulk JPQL: bypasses lifecycle callbacks
    }
}
