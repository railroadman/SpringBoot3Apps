package com.example.jwt;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiController {

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt, Authentication auth) {
        return Map.of("sub", jwt.getSubject(),
                "authorities", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    @GetMapping("/items")
    @PreAuthorize("hasAuthority('SCOPE_read')")
    public String read() {
        return "items (needs SCOPE_read)";
    }

    @PostMapping("/items")
    @PreAuthorize("hasAuthority('SCOPE_write')")
    public String write() {
        return "item created (needs SCOPE_write)";
    }
}
