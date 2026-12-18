package demo.ws;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:build/test-ws-app.db")
class AppTest {

    @Test
    void contextLoads() {
    }
}
