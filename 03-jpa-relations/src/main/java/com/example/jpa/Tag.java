package com.example.jpa;

import jakarta.persistence.*;

@Entity
public class Tag {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String name;

    protected Tag() {}
    public Tag(String name) { this.name = name; }
}
