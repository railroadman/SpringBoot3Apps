package com.example.jpa;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookController.class)
@Import(BookControllerTest.EmfConfig.class)
class BookControllerTest {

    @TestConfiguration
    static class EmfConfig {
        @Bean
        EntityManagerFactory emf() {
            EntityManagerFactory emf = mock(EntityManagerFactory.class);
            SessionFactory sf = mock(SessionFactory.class);
            Statistics st = mock(Statistics.class);
            when(emf.unwrap(SessionFactory.class)).thenReturn(sf);
            when(sf.getStatistics()).thenReturn(st);
            when(st.getPrepareStatementCount()).thenReturn(5L);
            return emf;
        }
    }

    @Autowired MockMvc mvc;
    @MockitoBean BookRepository repo;

    private Book book() {
        Author a = new Author("Ann");
        Book b = new Book("T1");
        a.add(b);
        b.tags.add(new Tag("z"));
        b.tags.add(new Tag("a"));
        return b;
    }

    @Test
    void nPlusOneReturnsBooksAndStatementCount() throws Exception {
        when(repo.findAllLazy()).thenReturn(List.of(book()));
        mvc.perform(get("/api/books/n-plus-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books[0].title").value("T1"))
                .andExpect(jsonPath("$.books[0].author").value("Ann"))
                .andExpect(jsonPath("$.books[0].tags[0]").value("a"))
                .andExpect(jsonPath("$.books[0].tags[1]").value("z"))
                .andExpect(jsonPath("$.sqlStatements").value(1));
    }

    @Test
    void entityGraphReturnsBooks() throws Exception {
        when(repo.findAllWithGraph()).thenReturn(List.of(book()));
        mvc.perform(get("/api/books/entity-graph"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books.length()").value(1))
                .andExpect(jsonPath("$.sqlStatements").value(1));
    }
}
