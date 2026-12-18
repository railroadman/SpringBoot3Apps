package com.example.jpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService service;

    private static Product product(String name) {
        Product p = new Product();
        p.setName(name);
        p.setCategory("cat");
        p.setPrice(new BigDecimal("5"));
        return p;
    }

    @Test
    void createReturnsProduct() throws Exception {
        when(service.create(any(Product.class))).thenReturn(product("A"));
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"A\",\"category\":\"cat\",\"price\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("A"));
    }

    @Test
    void allReturnsList() throws Exception {
        when(service.findAll()).thenReturn(List.of(product("A"), product("B")));
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getFoundAndNotFound() throws Exception {
        when(service.find(1L)).thenReturn(product("A"));
        when(service.find(2L)).thenReturn(null);
        mvc.perform(get("/products/1")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("A"));
        mvc.perform(get("/products/2")).andExpect(status().isNotFound());
    }

    @Test
    void updateFoundAndNotFound() throws Exception {
        when(service.update(eq(1L), any(Product.class))).thenReturn(product("B"));
        when(service.update(eq(2L), any(Product.class))).thenReturn(null);
        String body = "{\"name\":\"B\",\"category\":\"cat\",\"price\":5}";
        mvc.perform(put("/products/1").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("B"));
        mvc.perform(put("/products/2").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNoContentAndNotFound() throws Exception {
        when(service.delete(1L)).thenReturn(true);
        when(service.delete(2L)).thenReturn(false);
        mvc.perform(delete("/products/1")).andExpect(status().isNoContent());
        mvc.perform(delete("/products/2")).andExpect(status().isNotFound());
    }

    @Test
    void searchUsesDefaultMinPrice() throws Exception {
        when(service.search("cat", BigDecimal.ZERO)).thenReturn(List.of(product("A")));
        mvc.perform(get("/products/search").param("category", "cat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void statsMapsRows() throws Exception {
        when(service.statsByCategory()).thenReturn(List.<Object[]>of(new Object[]{"cat", 2L, 7.5d}));
        mvc.perform(get("/products/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("cat"))
                .andExpect(jsonPath("$[0].count").value(2));
    }

    @Test
    void raiseReturnsUpdatedCount() throws Exception {
        when(service.raisePrices("cat", new BigDecimal("10"))).thenReturn(3);
        mvc.perform(post("/products/raise").param("category", "cat").param("percent", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updated").value(3));
    }
}
