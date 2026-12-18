package com.example.oauth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OAuthAppIntegrationTest {

    @BeforeAll
    static void ensureDbDir() throws Exception {
        Files.createDirectories(Path.of("build"));
        Files.deleteIfExists(Path.of("build", "test-oauth.db"));
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    UserRepository users;

    @Test
    void anonymousHomeShowsLoginLinks() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/oauth2/authorization/github")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/oauth2/authorization/google")));
    }

    @Test
    void anonymousProtectedPathRedirectsToLogin() throws Exception {
        mvc.perform(get("/secret"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void errorPathIsPermitted() throws Exception {
        mvc.perform(get("/error")).andExpect(status().is(org.hamcrest.Matchers.not(302)));
    }

    @Test
    void authenticatedHomeRendersUserEscaped() throws Exception {
        AppUser u = new AppUser();
        u.setProvider("github");
        u.setProviderId("1");
        u.setName("<b>Bob</b>");
        u.setEmail("bob@x.io");
        u.setLastLogin(Instant.parse("2024-01-01T00:00:00Z"));
        u = users.save(u);
        Long id = u.getId();

        mvc.perform(get("/").with(oauth2Login().attributes(a -> a.put("appUserId", id))))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Hello, &lt;b&gt;Bob&lt;/b&gt;")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("provider: github")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("bob@x.io")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("action='/logout'")));
    }

    @Test
    void protectedPathAllowedWhenAuthenticated() throws Exception {
        // authenticated -> passes security, no handler -> 404 (not redirect)
        mvc.perform(get("/secret").with(oauth2Login()))
                .andExpect(status().isNotFound());
    }

    @Test
    void logoutRedirectsHome() throws Exception {
        mvc.perform(post("/logout").with(oauth2Login()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void repositoryFindsByProviderAndProviderId() {
        AppUser u = new AppUser();
        u.setProvider("google");
        u.setProviderId("g-9");
        u.setName("G");
        users.save(u);

        assertThat(users.findByProviderAndProviderId("google", "g-9")).isPresent();
        assertThat(users.findByProviderAndProviderId("google", "nope")).isEmpty();
    }
}
