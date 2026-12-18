package demo.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {
    private static final String SECRET = "test-secret-test-secret-test-secret-0123456789";

    private final JwtService service = new JwtService(SECRET, 15, 7);

    @Test
    void accessTokenValidatesAndHasAccessType() {
        String token = service.createAccessToken("alice");
        assertThat(service.validate(token, "access")).isEqualTo("alice");
        assertThat(claimsOf(token)).contains("\"typ\":\"access\"");
    }

    @Test
    void refreshTokenValidatesAndHasRefreshType() {
        String token = service.createRefreshToken("bob");
        assertThat(service.validate(token, "refresh")).isEqualTo("bob");
        assertThat(claimsOf(token)).contains("\"typ\":\"refresh\"");
    }

    @Test
    void wrongTypeIsRejected() {
        String access = service.createAccessToken("alice");
        assertThatThrownBy(() -> service.validate(access, "refresh"))
                .isInstanceOf(JwtException.class).hasMessageContaining("Wrong token type");
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService expiring = new JwtService(SECRET, -1, 7);
        String token = expiring.createAccessToken("alice");
        assertThatThrownBy(() -> service.validate(token, "access")).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void tokenSignedWithOtherKeyIsRejected() {
        String token = new JwtService("other-secret-other-secret-other-secret-0123456", 15, 7).createAccessToken("alice");
        assertThatThrownBy(() -> service.validate(token, "access")).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenWithoutTypeIsRejected() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().subject("alice").signWith(key).compact();
        assertThatThrownBy(() -> service.validate(token, "access")).isInstanceOf(JwtException.class);
    }

    @Test
    void garbageTokenIsRejected() {
        assertThatThrownBy(() -> service.validate("not-a-jwt", "access")).isInstanceOf(JwtException.class);
    }

    @Test
    void refreshTokenLivesLongerThanAccessToken() {
        assertThat(expOf(service.createRefreshToken("a"))).isGreaterThan(expOf(service.createAccessToken("a")));
    }

    private static String claimsOf(String token) {
        return new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]), StandardCharsets.UTF_8);
    }

    private static long expOf(String token) {
        String json = claimsOf(token);
        int i = json.indexOf("\"exp\":") + 6;
        int j = i;
        while (Character.isDigit(json.charAt(j))) j++;
        return Long.parseLong(json.substring(i, j));
    }
}
