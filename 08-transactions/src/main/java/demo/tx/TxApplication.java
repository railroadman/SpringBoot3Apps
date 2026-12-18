package demo.tx;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TxApplication {

    public static void main(String[] args) {
        SpringApplication.run(TxApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(AccountRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Account("alice", 100));
                repo.save(new Account("bob", 50));
            }
        };
    }
}
