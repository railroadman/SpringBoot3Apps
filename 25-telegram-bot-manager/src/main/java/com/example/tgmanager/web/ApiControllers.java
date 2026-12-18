package com.example.tgmanager.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.tgmanager.dto.Dto.*;
import com.example.tgmanager.service.BotService;
import com.example.tgmanager.service.ChannelService;
import com.example.tgmanager.service.NewsService;
import com.example.tgmanager.service.StatsService;

import jakarta.validation.Valid;

public final class ApiControllers {

    private ApiControllers() {
    }

    @RestController
    @RequestMapping("/api/bots")
    public static class Bots {
        private final BotService service;

        public Bots(BotService service) {
            this.service = service;
        }

        @GetMapping
        public List<BotView> list() {
            return service.list();
        }

        @GetMapping("/{id}")
        public BotView get(@PathVariable Long id) {
            return service.view(id);
        }

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public BotView create(@Valid @RequestBody BotRequest r) {
            return service.register(r);
        }

        @PutMapping("/{id}")
        public BotView update(@PathVariable Long id, @Valid @RequestBody BotRequest r) {
            return service.update(id, r);
        }

        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void delete(@PathVariable Long id) {
            service.delete(id);
        }

        /** Live getMe check; also stores the result. */
        @GetMapping("/{id}/health")
        public BotView health(@PathVariable Long id) {
            return service.health(id);
        }
    }

    @RestController
    @RequestMapping("/api/channels")
    public static class Channels {
        private final ChannelService service;

        public Channels(ChannelService service) {
            this.service = service;
        }

        @GetMapping
        public List<ChannelView> list() {
            return service.list();
        }

        @GetMapping("/{id}")
        public ChannelView get(@PathVariable Long id) {
            return com.example.tgmanager.dto.Dto.channel(service.get(id));
        }

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public ChannelView register(@RequestBody ChannelRequest r) {
            return service.register(r);
        }

        @PutMapping("/{id}")
        public ChannelView update(@PathVariable Long id, @RequestBody ChannelRequest r) {
            return service.update(id, r);
        }

        @PostMapping("/{id}/verify")
        public ChannelView verify(@PathVariable Long id) {
            return service.verify(id);
        }

        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void delete(@PathVariable Long id) {
            service.delete(id);
        }

        @GetMapping("/{id}/stats/history")
        public List<StatPoint> history(@PathVariable Long id, @RequestParam(defaultValue = "100") int limit) {
            return service.history(id, limit);
        }
    }

    @RestController
    @RequestMapping("/api/news")
    public static class NewsApi {
        private final NewsService service;

        public NewsApi(NewsService service) {
            this.service = service;
        }

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public NewsView create(@Valid @RequestBody NewsRequest r) {
            return service.create(r);
        }

        @GetMapping
        public List<NewsView> list() {
            return service.list();
        }

        @GetMapping("/{id}")
        public NewsView get(@PathVariable Long id) {
            return service.get(id);
        }

        /** Re-send all FAILED deliveries of this news now. */
        @PostMapping("/{id}/retry")
        public NewsView retry(@PathVariable Long id) {
            return service.retry(id);
        }
    }

    @RestController
    @RequestMapping("/api")
    public static class Stats {
        private final StatsService service;

        public Stats(StatsService service) {
            this.service = service;
        }

        @GetMapping("/stats")
        public StatsView stats() {
            return service.stats();
        }

        /** Trigger bot health checks + subscriber snapshots now. */
        @PostMapping("/stats/refresh")
        public StatsView refresh() {
            service.refreshAll();
            return service.stats();
        }

        /** Simple health: status of every bot from the last getMe check. */
        @GetMapping("/health")
        public List<BotView> health() {
            return service.stats().bots();
        }
    }
}
