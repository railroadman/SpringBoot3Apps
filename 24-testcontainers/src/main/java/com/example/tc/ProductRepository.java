package com.example.tc;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // ILIKE is PostgreSQL-specific: it would fail on H2, which is the point of testing on a real DB
    @org.springframework.data.jpa.repository.Query(
            value = "select * from product where name ilike concat('%', :text, '%') order by id",
            nativeQuery = true)
    List<Product> searchByName(@org.springframework.data.repository.query.Param("text") String text);
}
