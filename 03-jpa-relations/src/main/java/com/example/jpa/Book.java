package com.example.jpa;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String title;

    // ManyToOne: EAGER by default -> make it LAZY explicitly
    @ManyToOne(fetch = FetchType.LAZY)
    Author author;

    // ManyToMany: LAZY by default
    @ManyToMany(cascade = CascadeType.PERSIST)
    Set<Tag> tags = new HashSet<>();

    protected Book() {}
    public Book(String title) { this.title = title; }
}
