package com.example.tc;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.core.AutoConfigureCache;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

/** Web slice with a mocked service: no database, Redis, Kafka or Docker. The controller has no bean validation. */
@WebMvcTest(ProductController.class)
@AutoConfigureCache
class ProductControllerTest {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    ProductService service;

    private static Product product(Long id, String name, String price) {
        Product p = new Product(name, new BigDecimal(price));
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    @Test
    void createReturns201() throws Exception {
        when(service.create(any(Product.class))).thenReturn(product(1L, "Laptop", "999.90"));

        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Laptop\",\"price\":999.90}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void getReturnsProduct() throws Exception {
        when(service.get(1L)).thenReturn(product(1L, "Mouse", "10.00"));

        mvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse"))
                .andExpect(jsonPath("$.price").value(10.00));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.get(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mvc.perform(get("/products/99")).andExpect(status().isNotFound());
    }

    @Test
    void listReturnsArray() throws Exception {
        when(service.list()).thenReturn(List.of(product(1L, "A", "1"), product(2L, "B", "2")));

        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void updateReturnsUpdated() throws Exception {
        when(service.update(eq(1L), any(Product.class))).thenReturn(product(1L, "New", "2"));

        mvc.perform(put("/products/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New\",\"price\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New"));
    }

    @Test
    void updateMissingReturns404() throws Exception {
        when(service.update(eq(5L), any(Product.class))).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mvc.perform(put("/products/5").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"x\",\"price\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/products/3")).andExpect(status().isNoContent());

        verify(service).delete(3L);
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest());
    }
}
