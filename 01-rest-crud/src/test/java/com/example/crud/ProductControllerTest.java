package com.example.crud;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final String VALID = "{\"name\":\"Pen\",\"price\":1.50,\"quantity\":3}";

    @Autowired MockMvc mvc;
    @MockitoBean ProductRepository repo;

    private static Product product(Long id) {
        Product p = new Product();
        p.setId(id);
        p.setName("Pen");
        p.setPrice(new BigDecimal("1.50"));
        p.setQuantity(3);
        return p;
    }

    @Test
    void listReturnsAll() throws Exception {
        when(repo.findAll()).thenReturn(List.of(product(1L), product(2L)));
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Pen"));
    }

    @Test
    void getReturnsProduct() throws Exception {
        when(repo.findById(1L)).thenReturn(Optional.of(product(1L)));
        mvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.quantity").value(3));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        mvc.perform(get("/api/products/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Product 9 not found"));
    }

    @Test
    void getBadIdReturns400() throws Exception {
        mvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed request"));
    }

    @Test
    void createReturns201AndResetsId() throws Exception {
        when(repo.save(any(Product.class))).thenAnswer(i -> {
            Product p = i.getArgument(0);
            p.setId(5L);
            return p;
        });
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":77,\"name\":\"Pen\",\"price\":1.50,\"quantity\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void createInvalidReturns400WithErrors() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"price\":-1,\"quantity\":-2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.price").exists())
                .andExpect(jsonPath("$.errors.quantity").exists());
        verify(repo, never()).save(any());
    }

    @Test
    void createMalformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed request"));
    }

    @Test
    void updateSavesWithPathId() throws Exception {
        when(repo.existsById(4L)).thenReturn(true);
        when(repo.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/api/products/4").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    void updateMissingReturns404() throws Exception {
        when(repo.existsById(4L)).thenReturn(false);
        mvc.perform(put("/api/products/4").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotFound());
        verify(repo, never()).save(any());
    }

    @Test
    void deleteReturns204() throws Exception {
        when(repo.existsById(2L)).thenReturn(true);
        mvc.perform(delete("/api/products/2")).andExpect(status().isNoContent());
        verify(repo).deleteById(2L);
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        when(repo.existsById(2L)).thenReturn(false);
        mvc.perform(delete("/api/products/2")).andExpect(status().isNotFound());
        verify(repo, never()).deleteById(any());
    }

    @Test
    void unexpectedErrorReturns500() throws Exception {
        when(repo.findAll()).thenThrow(new IllegalStateException("boom"));
        mvc.perform(get("/api/products"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Unexpected error"));
    }
}
