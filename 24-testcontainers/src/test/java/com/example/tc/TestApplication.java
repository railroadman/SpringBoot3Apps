package com.example.tc;

import org.springframework.boot.SpringApplication;

/** Dev-time launcher: `gradle bootTestRun` starts the app with throwaway containers. */
public class TestApplication {

    public static void main(String[] args) {
        SpringApplication.from(ProductApplication::main).with(ContainersConfig.class).run(args);
    }
}
