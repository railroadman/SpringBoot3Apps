package demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ActuatorTest {
    @Autowired MockMvc mvc;

    @Test
    void healthHasSqliteAndRequestIdHeader() throws Exception {
        mvc.perform(get("/actuator/health").header("X-Request-Id", "t1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", "t1"))
                .andExpect(jsonPath("$.components.sqlite.status").value("UP"));
    }
}
