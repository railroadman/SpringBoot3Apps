package com.example.crud;

public class NotFoundException extends RuntimeException {
    public NotFoundException(Long id) {
        super("Product " + id + " not found");
    }
}