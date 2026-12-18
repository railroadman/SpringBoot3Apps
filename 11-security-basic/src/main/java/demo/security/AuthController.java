package demo.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {
    record RegisterRequest(@NotBlank String username, @NotBlank @Size(min = 4) String password) {}

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest r) {
        if (users.findByUsername(r.username()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "username taken"));
        }
        AppUser u = users.save(new AppUser(r.username(), encoder.encode(r.password())));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", u.getId(), "username", u.getUsername()));
    }

    @GetMapping("/public/hello")
    Map<String, String> hello() {
        return Map.of("message", "hello, anyone");
    }

    @GetMapping("/api/me")
    Map<String, Object> me(Authentication auth) {
        return Map.of("username", auth.getName(), "authorities", auth.getAuthorities().toString());
    }
}
