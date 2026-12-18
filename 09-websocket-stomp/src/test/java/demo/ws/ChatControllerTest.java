package demo.ws;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChatControllerTest {

    MockMvc mvc;
    ChatMessageRepository repo;

    @BeforeEach
    void setUp() {
        repo = mock(ChatMessageRepository.class);
        mvc = MockMvcBuilders.standaloneSetup(new ChatController(repo)).build();
    }

    private static ChatMessage msg(String s, String c) {
        ChatMessage m = new ChatMessage();
        m.setSender(s);
        m.setContent(c);
        m.setSentAt(Instant.parse("2024-01-01T00:00:00Z"));
        return m;
    }

    @Test
    void historyReturnsOldestFirst() throws Exception {
        List<ChatMessage> desc = new ArrayList<>(List.of(msg("a", "newest"), msg("b", "oldest")));
        when(repo.findTop50ByOrderByIdDesc()).thenReturn(desc);

        mvc.perform(get("/api/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("oldest"))
                .andExpect(jsonPath("$[1].content").value("newest"));
    }

    @Test
    void chatPersistsAndReturnsMessage() {
        ChatMessageRepository r = mock(ChatMessageRepository.class);
        when(r.save(any(ChatMessage.class))).thenAnswer(i -> i.getArgument(0));

        ChatMessage out = new ChatController(r).chat(new ChatController.Incoming("bob", "hi"));

        assertThat(out.getSender()).isEqualTo("bob");
        assertThat(out.getContent()).isEqualTo("hi");
        assertThat(out.getSentAt()).isNotNull();
    }

    @Test
    void incomingRecordAccessors() {
        ChatController.Incoming in = new ChatController.Incoming("x", "y");
        assertThat(in.sender()).isEqualTo("x");
        assertThat(in.content()).isEqualTo("y");
    }
}
