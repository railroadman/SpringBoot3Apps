package com.example.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;

class TokenControllerTest {

    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder enc = mock(PasswordEncoder.class);
    private final JwtEncoder jwtEncoder = mock(JwtEncoder.class);
    private final TokenController controller = new TokenController(users, enc, jwtEncoder);

    @Test
    void issuesTokenWithIntersectedScope() {
        when(users.findByUsername("u")).thenReturn(Optional.of(new AppUser("u", "hash", "read write")));
        when(enc.matches("pw", "hash")).thenReturn(true);
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(
                new Jwt("tok", Instant.now(), Instant.now().plusSeconds(60), Map.of("alg", "RS256"), Map.of("sub", "u")));

        Map<String, Object> r = controller.token(new TokenController.TokenRequest("u", "pw", "write"));

        assertThat(r).containsEntry("access_token", "tok").containsEntry("scope", "write");
    }

    @Test
    void rejectsBadPassword() {
        when(users.findByUsername("u")).thenReturn(Optional.of(new AppUser("u", "hash", "read")));
        when(enc.matches("bad", "hash")).thenReturn(false);

        assertThatThrownBy(() -> controller.token(new TokenController.TokenRequest("u", "bad", null)))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("401");
    }

    @Test
    void rejectsUnknownUser() {
        when(users.findByUsername("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.token(new TokenController.TokenRequest("x", "p", null)))
                .isInstanceOf(ResponseStatusException.class);
    }
}
