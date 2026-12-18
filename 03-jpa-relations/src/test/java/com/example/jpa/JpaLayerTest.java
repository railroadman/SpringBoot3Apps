package com.example.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(DataSeeder.class)
class JpaLayerTest {

    @Autowired DataSeeder seeder;
    @Autowired BookRepository repo;
    @Autowired EntityManager em;

    @Test
    void seederPopulatesOnceAndIsIdempotent() {
        seeder.run();
        seeder.run();
        em.flush();
        Long authors = em.createQuery("select count(a) from Author a", Long.class).getSingleResult();
        Long tags = em.createQuery("select count(t) from Tag t", Long.class).getSingleResult();
        assertThat(authors).isEqualTo(4);
        assertThat(tags).isEqualTo(3);
        assertThat(repo.count()).isEqualTo(12);
    }

    @Test
    void repositoryQueriesReturnAllBooks() {
        seeder.run();
        em.flush();
        em.clear();
        List<Book> lazy = repo.findAllLazy();
        assertThat(lazy).hasSize(12);
        em.clear();
        List<Book> graph = repo.findAllWithGraph();
        assertThat(graph).hasSize(12);
        assertThat(graph).allSatisfy(b -> {
            assertThat(b.author.name).startsWith("Author");
            assertThat(b.tags).hasSize(2);
        });
    }
}
