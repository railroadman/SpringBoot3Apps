package com.example.tgmanager.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.dto.Dto.BotView;
import com.example.tgmanager.dto.Dto.ChannelView;
import com.example.tgmanager.dto.Dto.NewsView;
import com.example.tgmanager.dto.Dto.StatPoint;
import com.example.tgmanager.dto.Dto.StatsView;
import com.example.tgmanager.dto.Dto.Totals;
import com.example.tgmanager.service.ApiException;
import com.example.tgmanager.service.BotService;
import com.example.tgmanager.service.ChannelService;
import com.example.tgmanager.service.NewsService;
import com.example.tgmanager.service.StatsService;
import com.example.tgmanager.telegram.TelegramApiException;

@WebMvcTest(controllers = { ApiControllers.Bots.class, ApiControllers.Channels.class, ApiControllers.NewsApi.class,
        ApiControllers.Stats.class })
class ApiControllersTest {

    @Autowired MockMvc mvc;
    @MockitoBean BotService bots;
    @MockitoBean ChannelService channels;
    @MockitoBean NewsService news;
    @MockitoBean StatsService stats;

    static BotView botView() {
        return new BotView(1L, "n", "u", "1234****abcd", "OK", null, Instant.EPOCH, Instant.EPOCH);
    }

    static ChannelView channelView() {
        return new ChannelView(2L, 1L, "-100", "u", "T", "channel", true, Instant.EPOCH);
    }

    static NewsView newsView() {
        return new NewsView(3L, "T", "B", "DONE", null, Instant.EPOCH, List.of());
    }

    // ---- bots ----

    @Test
    void botsList() throws Exception {
        when(bots.list()).thenReturn(List.of(botView()));
        mvc.perform(get("/api/bots")).andExpect(status().isOk()).andExpect(jsonPath("$[0].token").value("1234****abcd"));
    }

    @Test
    void botsGet() throws Exception {
        when(bots.view(1L)).thenReturn(botView());
        mvc.perform(get("/api/bots/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void botsGetNotFound() throws Exception {
        when(bots.view(9L)).thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Bot not found: 9"));
        mvc.perform(get("/api/bots/9")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Bot not found: 9")).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void botsCreateReturns201() throws Exception {
        when(bots.register(any())).thenReturn(botView());
        mvc.perform(post("/api/bots").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"n\",\"token\":\"123:abc\"}")).andExpect(status().isCreated());
    }

    @Test
    void botsCreateBlankNameIs400() throws Exception {
        mvc.perform(post("/api/bots").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"token\":\"x\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("name")));
    }

    @Test
    void botsCreateTelegramAuthErrorIs422() throws Exception {
        when(bots.register(any())).thenThrow(new TelegramApiException(401, "Unauthorized", null));
        mvc.perform(post("/api/bots").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"n\",\"token\":\"x\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void botsCreateTelegramServerErrorIs502() throws Exception {
        when(bots.register(any())).thenThrow(new TelegramApiException(500, "down", null));
        mvc.perform(post("/api/bots").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"n\",\"token\":\"x\"}"))
                .andExpect(status().isBadGateway());
    }

    @Test
    void botsUpdate() throws Exception {
        when(bots.update(eq(1L), any())).thenReturn(botView());
        mvc.perform(put("/api/bots/1").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"n\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void botsDeleteNoContentAndConflict() throws Exception {
        mvc.perform(delete("/api/bots/1")).andExpect(status().isNoContent());
        verify(bots).delete(1L);
        doThrow(new ApiException(HttpStatus.CONFLICT, "Bot has channels; delete them first")).when(bots).delete(2L);
        mvc.perform(delete("/api/bots/2")).andExpect(status().isConflict());
    }

    @Test
    void botsHealth() throws Exception {
        when(bots.health(1L)).thenReturn(botView());
        mvc.perform(get("/api/bots/1/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OK"));
    }

    // ---- channels ----

    @Test
    void channelsCrud() throws Exception {
        Channel c = new Channel();
        c.id = 2L;
        c.botId = 1L;
        c.chatId = "-100";
        when(channels.list()).thenReturn(List.of(channelView()));
        when(channels.get(2L)).thenReturn(c);
        when(channels.register(any())).thenReturn(channelView());
        when(channels.update(eq(2L), any())).thenReturn(channelView());
        when(channels.verify(2L)).thenReturn(channelView());
        when(channels.history(2L, 100)).thenReturn(List.of(new StatPoint(5, Instant.EPOCH)));

        mvc.perform(get("/api/channels")).andExpect(status().isOk());
        mvc.perform(get("/api/channels/2")).andExpect(status().isOk()).andExpect(jsonPath("$.chatId").value("-100"));
        mvc.perform(post("/api/channels").contentType(MediaType.APPLICATION_JSON).content("{\"botId\":1,\"chatId\":\"@c\"}"))
                .andExpect(status().isCreated());
        mvc.perform(put("/api/channels/2").contentType(MediaType.APPLICATION_JSON).content("{\"chatId\":\"@c\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/channels/2/verify")).andExpect(status().isOk());
        mvc.perform(get("/api/channels/2/stats/history")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subscribers").value(5));
        mvc.perform(delete("/api/channels/2")).andExpect(status().isNoContent());
        verify(channels).delete(2L);
    }

    @Test
    void channelRegisterBotNotAdminIs422() throws Exception {
        when(channels.register(any())).thenThrow(new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Bot is not an administrator"));
        mvc.perform(post("/api/channels").contentType(MediaType.APPLICATION_JSON).content("{\"botId\":1,\"chatId\":\"@c\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    // ---- news ----

    @Test
    void newsCreateReturns201() throws Exception {
        when(news.create(any())).thenReturn(newsView());
        mvc.perform(post("/api/news").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"T\",\"body\":\"B\",\"all\":true}")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void newsCreateValidation() throws Exception {
        mvc.perform(post("/api/news").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\",\"body\":\"B\"}"))
                .andExpect(status().isBadRequest());
        String longTitle = "x".repeat(201);
        mvc.perform(post("/api/news").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"" + longTitle + "\",\"body\":\"B\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void newsListGetRetry() throws Exception {
        when(news.list()).thenReturn(List.of(newsView()));
        when(news.get(3L)).thenReturn(newsView());
        when(news.retry(3L)).thenReturn(newsView());
        mvc.perform(get("/api/news")).andExpect(status().isOk());
        mvc.perform(get("/api/news/3")).andExpect(status().isOk());
        mvc.perform(post("/api/news/3/retry")).andExpect(status().isOk());
    }

    // ---- stats ----

    @Test
    void statsEndpoints() throws Exception {
        StatsView sv = new StatsView(new Totals(1, 2, 3, 4, 5, 6, 7, 8), List.of(), List.of(botView()));
        when(stats.stats()).thenReturn(sv);
        mvc.perform(get("/api/stats")).andExpect(status().isOk()).andExpect(jsonPath("$.totals.channels").value(2));
        mvc.perform(post("/api/stats/refresh")).andExpect(status().isOk());
        verify(stats).refreshAll();
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$[0].username").value("u"));
    }
}
