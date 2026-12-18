package com.example.caching;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerExtraTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService service;

    @Test
    @WithMockUser(roles = "USER")
    void userCanGetById() throws Exception {
        Product p = new Product("A", 1.5);
        p.setId(1L);
        given(service.get(1L)).willReturn(p);

        mvc.perform(get("/api/products/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.price").value(1.5));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUpdate() throws Exception {
        Product p = new Product("U", 2.0);
        p.setId(2L);
        given(service.update(eq(2L), any(Product.class))).willReturn(p);

        mvc.perform(put("/api/products/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"U\",\"price\":2}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("U"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUnknownReturns404() throws Exception {
        given(service.update(eq(8L), any(Product.class))).willThrow(new ProductNotFoundException(8L));

        mvc.perform(put("/api/products/8")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"U\",\"price\":2}"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidUpdateReturns400() throws Exception {
        mvc.perform(put("/api/products/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"price\":-1}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUnknownReturns404() throws Exception {
        org.mockito.Mockito.doThrow(new ProductNotFoundException(7L)).when(service).delete(7L);

        mvc.perform(delete("/api/products/7")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanEvictCache() throws Exception {
        mvc.perform(delete("/api/products/cache")).andExpect(status().isNoContent());

        verify(service).evictAll();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotEvictOrUpdateOrDelete() throws Exception {
        mvc.perform(delete("/api/products/cache")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/products/1")).andExpect(status().isForbidden());
        mvc.perform(put("/api/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"U\",\"price\":2}"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanAlsoRead() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isOk());
    }
}
