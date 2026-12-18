package demo.bookstore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({BookController.class, Errors.Handler.class})
class BookControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    BookService service;

    private static Book book(String id) {
        return new Book(id, "isbn-" + id, "Title " + id, List.of("A"), List.of("sci-fi"), "Tor", 2000, 300,
                20.0, 5, 4.5, "en", "desc", Instant.EPOCH);
    }

    @Test
    void search() throws Exception {
        when(service.search(any(BookFilter.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(book("1"), book("2"))));
        mvc.perform(get("/books").param("genre", "sci-fi").param("minPrice", "10").param("inStock", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].isbn").value("isbn-1"));
    }

    @Test
    void notFound() throws Exception {
        when(service.get("x")).thenThrow(new Errors.NotFoundException("Book x"));
        mvc.perform(get("/books/x")).andExpect(status().isNotFound());
    }

    @Test
    void createValidates() throws Exception {
        mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"\",\"title\":\"t\",\"authors\":[\"a\"],\"year\":2000}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create() throws Exception {
        when(service.create(any(BookRequest.class))).thenReturn(book("1"));
        mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"i\",\"title\":\"t\",\"authors\":[\"a\"],\"year\":2000,\"price\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void outOfStockIs409() throws Exception {
        when(service.adjustStock("1", -9)).thenThrow(new Errors.ConflictException("Not enough stock"));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/books/1/stock")
                        .param("delta", "-9"))
                .andExpect(status().isConflict());
    }
}
