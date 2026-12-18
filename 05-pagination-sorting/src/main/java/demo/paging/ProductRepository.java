package demo.paging;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Page: runs an extra COUNT query (total elements/pages known)
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Slice: no COUNT query, only knows whether a next slice exists
    Slice<Product> findSliceByNameContainingIgnoreCase(String name, Pageable pageable);
}
