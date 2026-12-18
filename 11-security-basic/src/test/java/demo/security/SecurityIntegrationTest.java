package demo.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite:build/test-security.db",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    private void register(String user, String pass) throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void publicEndpointOpen() throws Exception {
        mvc.perform(get("/public/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("hello, anyone"));
    }

    @Test
    void registerStoresHashedPasswordAndRejectsDuplicate() throws Exception {
        register("alice", "secret1");
        assertThat(users.findByUsername("alice")).hasValueSatisfying(u -> {
            assertThat(u.getPassword()).isNotEqualTo("secret1");
            assertThat(encoder.matches("secret1", u.getPassword())).isTrue();
        });
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("username taken"));
    }

    @Test
    void registerValidation() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"abc\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void protectedEndpointRequiresAuth() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void meWithBasicAuth() throws Exception {
        register("carol", "secret1");
        mvc.perform(get("/api/me").with(httpBasic("carol", "secret1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("carol"))
                .andExpect(jsonPath("$.authorities").value(containsString("ROLE_USER")));
    }

    @Test
    void wrongPasswordRejected() throws Exception {
        register("dave", "secret1");
        mvc.perform(get("/api/me").with(httpBasic("dave", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminForbiddenForUser() throws Exception {
        register("erin", "secret1");
        mvc.perform(get("/admin/x").with(httpBasic("erin", "secret1")))
                .andExpect(status().isForbidden());
    }
}
