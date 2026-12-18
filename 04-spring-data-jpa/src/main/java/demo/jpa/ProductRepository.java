package demo.jpa;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // Derived queries
    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByPriceBetweenAndActiveTrueOrderByPriceAsc(BigDecimal min, BigDecimal max);

    Page<Product> findByNameContainingIgnoreCase(String text, Pageable pageable);

    long countByCategory(String category);

    // @Query (JPQL)
    @Query("select p from Product p where p.stock > :min order by p.stock desc")
    List<Product> inStockMoreThan(@Param("min") int min);

    // @Query (native)
    @Query(value = "select * from product where stock = 0", nativeQuery = true)
    List<Product> outOfStockNative();

    // Interface projection
    List<ProductSummary> findSummaryByCategory(String category);

    // DTO projection
    @Query("select new demo.jpa.ProductDto(p.name, p.category, p.price) from Product p where p.active = true")
    List<ProductDto> activeAsDto();
}
