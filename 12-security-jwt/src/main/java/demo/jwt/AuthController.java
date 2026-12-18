package demo.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {
    record Credentials(@NotBlank String username, @NotBlank String password) {}
    record RefreshRequest(@NotBlank String refreshToken) {}
    record Tokens(String accessToken, String refreshToken) {}

    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(AuthenticationManager authManager, JwtService jwt, UserRepository users, PasswordEncoder encoder) {
        this.authManager = authManager;
        this.jwt = jwt;
        this.users = users;
        this.encoder = encoder;
    }

    @PostMapping("/auth/register")
    ResponseEntity<?> register(@Valid @RequestBody Credentials c) {
        if (users.findByUsername(c.username()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "username taken"));
        }
        users.save(new AppUser(c.username(), encoder.encode(c.password())));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("username", c.username()));
    }

    @PostMapping("/auth/login")
    ResponseEntity<?> login(@Valid @RequestBody Credentials c) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(c.username(), c.password()));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "bad credentials"));
        }
        return ResponseEntity.ok(new Tokens(jwt.createAccessToken(c.username()), jwt.createRefreshToken(c.username())));
    }

    @PostMapping("/auth/refresh")
    ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest r) {
        try {
            String user = jwt.validate(r.refreshToken(), "refresh");
            return ResponseEntity.ok(new Tokens(jwt.createAccessToken(user), jwt.createRefreshToken(user)));
        } catch (JwtException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "invalid refresh token"));
        }
    }

    @GetMapping("/api/me")
    Map<String, String> me(java.security.Principal p) {
        return Map.of("username", p.getName());
    }
}
