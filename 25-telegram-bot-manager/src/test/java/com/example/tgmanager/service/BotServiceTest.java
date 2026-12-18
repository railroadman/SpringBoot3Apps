package com.example.tgmanager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Repositories.BotRepository;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.dto.Dto.BotRequest;
import com.example.tgmanager.dto.Dto.BotView;
import com.example.tgmanager.telegram.TelegramApiException;
import com.example.tgmanager.telegram.TelegramClient;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BotServiceTest {

    static final ObjectMapper JSON = new ObjectMapper();

    @Mock BotRepository bots;
    @Mock ChannelRepository channels;
    @Mock TelegramClient client;

    BotService service;

    @BeforeEach
    void setUp() {
        service = new BotService(bots, channels, client);
        when(bots.save(any(Bot.class))).thenAnswer(i -> i.getArgument(0));
    }

    static Bot bot(long id, String token) {
        Bot b = new Bot();
        b.id = id;
        b.name = "n";
        b.token = token;
        return b;
    }

    @Test
    void registerVerifiesAndMasksToken() throws Exception {
        when(bots.existsByToken("123456789:ABCDEFGH")).thenReturn(false);
        when(client.getMe("123456789:ABCDEFGH")).thenReturn(JSON.readTree("{\"id\":55,\"username\":\"bot1\"}"));

        BotView v = service.register(new BotRequest("My", "123456789:ABCDEFGH"));

        assertThat(v.token()).isEqualTo("1234****EFGH").doesNotContain("56789");
        assertThat(v.status()).isEqualTo("OK");
        assertThat(v.username()).isEqualTo("bot1");
    }

    @Test
    void registerFailsWhenGetMeFails() {
        when(client.getMe("tok-tok-tok-tok")).thenThrow(new TelegramApiException(401, "Unauthorized", null));

        assertThatThrownBy(() -> service.register(new BotRequest("My", "tok-tok-tok-tok")))
                .isInstanceOf(TelegramApiException.class);
        verify(bots, never()).save(any());
    }

    @Test
    void registerBlankTokenIs400() {
        assertThatThrownBy(() -> service.register(new BotRequest("My", " ")))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.register(new BotRequest("My", null))).isInstanceOf(ApiException.class);
    }

    @Test
    void registerDuplicateIs409() {
        when(bots.existsByToken("dup")).thenReturn(true);
        assertThatThrownBy(() -> service.register(new BotRequest("My", "dup")))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void getUnknownIs404() {
        when(bots.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(1L))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void listAndView() {
        Bot b = bot(1, "abcdefghijkl");
        when(bots.findAll()).thenReturn(List.of(b));
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        assertThat(service.list()).hasSize(1);
        assertThat(service.view(1L).token()).isEqualTo("abcd****ijkl");
    }

    @Test
    void shortTokenFullyMasked() {
        Bot b = bot(1, "short");
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        assertThat(service.view(1L).token()).isEqualTo("****");
    }

    @Test
    void updateNameOnlyDoesNotCallTelegram() {
        Bot b = bot(1, "abcdefghijkl");
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        BotView v = service.update(1L, new BotRequest("New", null));
        assertThat(v.name()).isEqualTo("New");
        verify(client, never()).getMe(any());
    }

    @Test
    void updateWithNewTokenReverifies() throws Exception {
        Bot b = bot(1, "abcdefghijkl");
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        when(client.getMe("newtoken12345")).thenReturn(JSON.readTree("{\"id\":9,\"username\":\"x\"}"));
        service.update(1L, new BotRequest("New", "newtoken12345"));
        assertThat(b.token).isEqualTo("newtoken12345");
        assertThat(b.telegramId).isEqualTo(9L);
    }

    @Test
    void deleteWithChannelsIs409() {
        when(bots.findById(1L)).thenReturn(Optional.of(bot(1, "abcdefghijkl")));
        when(channels.countByBotId(1L)).thenReturn(2L);
        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(bots, never()).delete(any());
    }

    @Test
    void deleteWithoutChannels() {
        Bot b = bot(1, "abcdefghijkl");
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        when(channels.countByBotId(1L)).thenReturn(0L);
        service.delete(1L);
        verify(bots).delete(b);
    }

    @Test
    void healthFailureIsStoredNotThrown() {
        Bot b = bot(1, "abcdefghijkl");
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        when(client.getMe(b.token)).thenThrow(new TelegramApiException(401, "Unauthorized", null));

        BotView v = service.health(1L);

        assertThat(v.status()).isEqualTo("FAIL");
        assertThat(v.lastError()).contains("Unauthorized");
        assertThat(v.lastCheckAt()).isNotNull();
    }

    @Test
    void healthSuccess() throws Exception {
        Bot b = bot(1, "abcdefghijkl");
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        when(client.getMe(b.token)).thenReturn(JSON.readTree("{\"id\":3}"));
        BotView v = service.health(1L);
        assertThat(v.status()).isEqualTo("OK");
        assertThat(v.username()).isNull();
    }
}
