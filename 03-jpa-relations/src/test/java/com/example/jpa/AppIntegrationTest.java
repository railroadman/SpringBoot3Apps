package com.example.jpa;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:build/test-boot.db")
@AutoConfigureMockMvc
class AppIntegrationTest {

    @Autowired MockMvc mvc;

    @Test
    void nPlusOneEndpointUsesManyStatements() throws Exception {
        mvc.perform(get("/api/books/n-plus-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books.length()").value(12))
                .andExpect(jsonPath("$.sqlStatements").isNumber());
    }

    @Test
    void entityGraphEndpointReturnsAllBooks() throws Exception {
        mvc.perform(get("/api/books/entity-graph"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books.length()").value(12))
                .andExpect(jsonPath("$.books[0].tags.length()").value(2));
    }
}
