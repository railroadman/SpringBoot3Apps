package demo.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {

    // derived query
    List<Product> findByCategoryOrderByPriceAsc(String category);

    // explicit JSON query
    @Query("{ 'price': { $gte: ?0, $lte: ?1 } }")
    List<Product> findInPriceRange(double min, double max);

    List<Product> findByTagsContaining(String tag);
}
