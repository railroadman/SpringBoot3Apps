package com.example.jpa;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

@Component
public class DataSeeder implements CommandLineRunner {

    private final EntityManager em;

    DataSeeder(EntityManager em) { this.em = em; }

    @Override
    @Transactional
    public void run(String... args) {
        Long count = em.createQuery("select count(a) from Author a", Long.class).getSingleResult();
        if (count > 0) return;
        Tag java = new Tag("java"), db = new Tag("db"), spring = new Tag("spring");
        em.persist(java); em.persist(db); em.persist(spring);
        for (int i = 1; i <= 4; i++) {
            Author a = new Author("Author " + i);
            for (int j = 1; j <= 3; j++) {
                Book b = new Book("Book " + i + "." + j);
                b.tags.add(java);
                b.tags.add(j % 2 == 0 ? db : spring);
                a.add(b);
            }
            em.persist(a);
        }
    }
}
