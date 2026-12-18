package com.example.jpa;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Plain findAll(): author and tags loaded lazily later -> N+1
    @Query("select b from Book b")
    List<Book> findAllLazy();

    // One query with joins for author and tags
    @EntityGraph(attributePaths = {"author", "tags"})
    @Query("select distinct b from Book b")
    List<Book> findAllWithGraph();
}
