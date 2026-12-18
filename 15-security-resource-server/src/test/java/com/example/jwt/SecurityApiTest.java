package com.example.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.File;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityApiTest {

    static {
        // temp SQLite file lives under build/ (see src/test/resources/application.properties)
        new File("build").mkdirs();
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtAuthenticationConverter converter;

    private String body(String u, String p, String scope) throws Exception {
        return om.writeValueAsString(new TokenController.TokenRequest(u, p, scope));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> issue(String u, String p, String scope) throws Exception {
        MvcResult r = mvc.perform(post("/token").contentType(MediaType.APPLICATION_JSON).content(body(u, p, scope)))
                .andExpect(status().isOk()).andReturn();
        return om.readValue(r.getResponse().getContentAsString(), Map.class);
    }

    @Test
    void seedCreatedUsers() {
        assertThat(users.findByUsername("alice")).isPresent();
        assertThat(users.findByUsername("bob")).get().satisfies(u -> {
            assertThat(u.getScopes()).isEqualTo("read");
            assertThat(encoder.matches("bob123", u.getPassword())).isTrue();
        });
    }

    @Test
    void tokenValidCredentialsAllScopes() throws Exception {
        Map<String, Object> t = issue("alice", "alice123", null);
        assertThat(t.get("scope")).isEqualTo("read write");
        assertThat(t.get("token_type")).isEqualTo("Bearer");
        assertThat(t.get("expires_in")).isEqualTo(900);
        assertThat((String) t.get("access_token")).isNotBlank();
    }

    @Test
    void tokenScopeIsIntersectedWithUserScopes() throws Exception {
        assertThat(issue("alice", "alice123", "read").get("scope")).isEqualTo("read");
        assertThat(issue("bob", "bob123", "read write").get("scope")).isEqualTo("read");
        assertThat(issue("alice", "alice123", "  ").get("scope")).isEqualTo("read write");
    }

    @Test
    void tokenWrongPasswordIs401() throws Exception {
        mvc.perform(post("/token").contentType(MediaType.APPLICATION_JSON).content(body("alice", "nope", null)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenUnknownUserIs401() throws Exception {
        mvc.perform(post("/token").contentType(MediaType.APPLICATION_JSON).content(body("ghost", "x", null)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void issuedTokenWorksEndToEnd() throws Exception {
        String bob = (String) issue("bob", "bob123", null).get("access_token");
        mvc.perform(get("/items").header("Authorization", "Bearer " + bob)).andExpect(status().isOk());
        mvc.perform(post("/items").header("Authorization", "Bearer " + bob)).andExpect(status().isForbidden());
        mvc.perform(get("/me").header("Authorization", "Bearer " + bob))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sub").value("bob"))
                .andExpect(jsonPath("$.authorities[0]").value("SCOPE_read"));

        String alice = (String) issue("alice", "alice123", null).get("access_token");
        mvc.perform(post("/items").header("Authorization", "Bearer " + alice)).andExpect(status().isOk());
    }

    @Test
    void invalidBearerTokenIs401() throws Exception {
        mvc.perform(get("/items").header("Authorization", "Bearer garbage")).andExpect(status().isUnauthorized());
    }

    @Test
    void noTokenIs401() throws Exception {
        mvc.perform(get("/items")).andExpect(status().isUnauthorized());
        mvc.perform(get("/me")).andExpect(status().isUnauthorized());
        mvc.perform(post("/items")).andExpect(status().isUnauthorized());
    }

    @Test
    void itemsGetNeedsReadScope() throws Exception {
        mvc.perform(get("/items").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andExpect(status().isOk());
        mvc.perform(get("/items").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_write"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void itemsPostNeedsWriteScope() throws Exception {
        mvc.perform(post("/items").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_write"))))
                .andExpect(status().isOk());
        mvc.perform(post("/items").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void meReturnsSubjectAndAuthorities() throws Exception {
        mvc.perform(get("/me").with(jwt().jwt(j -> j.subject("carol"))
                        .authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sub").value("carol"))
                .andExpect(jsonPath("$.authorities[0]").value("SCOPE_read"));
    }

    @Test
    void converterMapsScopeClaimToScopeAuthorities() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("x").claim("scope", "read write").build();
        JwtAuthenticationToken auth = (JwtAuthenticationToken) converter.convert(jwt);
        List<String> names = auth.getAuthorities().stream().map(a -> a.getAuthority()).sorted().toList();
        assertThat(names).containsExactly("SCOPE_read", "SCOPE_write");
        assertThat(auth.getName()).isEqualTo("x");
    }
}
