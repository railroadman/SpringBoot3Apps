package demo.jwt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ObjectMapper mapper;

    @BeforeAll
    static void ensureDbFolder() throws Exception {
        Files.createDirectories(Path.of("build"));
    }

    private static String creds(String u, String p) {
        return "{\"username\":\"" + u + "\",\"password\":\"" + p + "\"}";
    }

    private MvcResult register(String u, String p) throws Exception {
        return mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(creds(u, p))).andReturn();
    }

    private JsonNode login(String u, String p) throws Exception {
        MvcResult r = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(creds(u, p)))
                .andExpect(status().isOk()).andReturn();
        return mapper.readTree(r.getResponse().getContentAsString());
    }

    @Test
    void registerCreatesUserWithHashedPasswordAndRejectsDuplicate() throws Exception {
        assertThat(register("reg1", "secret").getResponse().getStatus()).isEqualTo(201);
        assertThat(users.findByUsername("reg1")).isPresent();
        assertThat(users.findByUsername("reg1").get().getPasswordHash()).isNotEqualTo("secret");
        assertThat(register("reg1", "secret").getResponse().getStatus()).isEqualTo(409);
    }

    @Test
    void registerValidatesBody() throws Exception {
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(creds("", "x")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginFailsWithBadPasswordAndUnknownUser() throws Exception {
        register("log1", "secret");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(creds("log1", "wrong")))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("bad credentials"));
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(creds("nobody", "x")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullFlowLoginMeRefresh() throws Exception {
        register("flow", "secret");
        JsonNode tokens = login("flow", "secret");
        String access = tokens.get("accessToken").asText();
        String refresh = tokens.get("refreshToken").asText();

        mvc.perform(get("/api/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("flow"));

        mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void refreshRejectsAccessTokenAndGarbage() throws Exception {
        register("ref", "secret");
        String access = login("ref", "secret").get("accessToken").asText();
        mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + access + "\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"junk\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRequiresValidAccessToken() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me").header("Authorization", "Bearer junk")).andExpect(status().isUnauthorized());
        register("acc", "secret");
        String refresh = login("acc", "secret").get("refreshToken").asText();
        mvc.perform(get("/api/me").header("Authorization", "Bearer " + refresh)).andExpect(status().isUnauthorized());
    }
}
