package com.example.jwt;

import java.io.File;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(App.class, args);
    }
}
