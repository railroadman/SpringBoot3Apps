package demo.redis;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RedisApplication {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("data")); // SQLite needs the folder to exist
        SpringApplication.run(RedisApplication.class, args);
    }
}
