package demo.mongo;

import com.mongodb.client.result.UpdateResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductRepository repo;

    @MockitoBean
    MongoTemplate template;

    private static Product p(String id, String name) {
        return new Product(id, name, "electronics", 100.0, List.of("work"));
    }

    @Test
    void all() throws Exception {
        when(repo.findAll()).thenReturn(List.of(p("1", "A"), p("2", "B")));
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("A"));
    }

    @Test
    void createIgnoresClientId() throws Exception {
        when(repo.save(any(Product.class))).thenReturn(p("gen", "Laptop"));
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"x\",\"name\":\"Laptop\",\"category\":\"electronics\",\"price\":100,\"tags\":[\"work\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("gen"));
        verify(repo).save(new Product(null, "Laptop", "electronics", 100.0, List.of("work")));
    }

    @Test
    void byCategory() throws Exception {
        when(repo.findByCategoryOrderByPriceAsc("electronics")).thenReturn(List.of(p("1", "A")));
        mvc.perform(get("/products/category/electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"));
    }

    @Test
    void range() throws Exception {
        when(repo.findInPriceRange(10.0, 500.0)).thenReturn(List.of(p("1", "A")));
        mvc.perform(get("/products/range").param("min", "10").param("max", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void rangeMissingParamIsBadRequest() throws Exception {
        mvc.perform(get("/products/range").param("min", "10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void byTag() throws Exception {
        when(repo.findByTagsContaining("work")).thenReturn(List.of(p("1", "A")));
        mvc.perform(get("/products/tag/work"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("A"));
    }

    @Test
    void raise() throws Exception {
        when(template.updateMulti(any(Query.class), any(UpdateDefinition.class), eq(Product.class)))
                .thenReturn(UpdateResult.acknowledged(3, 3L, null));
        mvc.perform(post("/products/category/electronics/raise").param("percent", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void stats() throws Exception {
        AggregationResults<CategoryStats> res = org.mockito.Mockito.mock(AggregationResults.class);
        when(res.getMappedResults()).thenReturn(List.of(new CategoryStats("electronics", 2, 1000.0, 1200.0)));
        when(template.aggregate(any(Aggregation.class), eq(Product.class), eq(CategoryStats.class))).thenReturn(res);
        mvc.perform(get("/products/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("electronics"))
                .andExpect(jsonPath("$[0].count").value(2))
                .andExpect(jsonPath("$[0].maxPrice").value(1200.0));
    }
}
