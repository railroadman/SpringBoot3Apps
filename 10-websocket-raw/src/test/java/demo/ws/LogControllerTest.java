package demo.ws;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class LogControllerTest {

    @Test
    void returnsLogsJson() throws Exception {
        MessageLogRepository repo = mock(MessageLogRepository.class);
        when(repo.findAll(any(Sort.class))).thenReturn(List.of(new MessageLog("a", "x"), new MessageLog("b", "y")));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new LogController(repo)).build();

        mvc.perform(get("/api/log"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].sender").value("a"))
                .andExpect(jsonPath("$[1].text").value("y"));
    }
}
