package demo.security;

import java.util.Map;

import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    // --- URL rules (SecurityConfig) ---
    @GetMapping("/api/public")
    Map<String, String> pub() { return Map.of("msg", "public"); }

    @GetMapping("/api/user/hello")
    Map<String, Object> user(Authentication a) { return info("user area", a); }

    @GetMapping("/api/manager/hello")
    Map<String, Object> manager(Authentication a) { return info("manager area", a); }

    @GetMapping("/api/admin/hello")
    Map<String, Object> admin(Authentication a) { return info("admin area", a); }

    // --- Method security ---
    @GetMapping("/api/reports")
    @PreAuthorize("hasRole('MANAGER')")
    Map<String, Object> reports(Authentication a) { return info("reports", a); }

    @DeleteMapping("/api/reports/{id}")
    @Secured("ROLE_ADMIN")
    Map<String, Object> deleteReport(@PathVariable long id) { return Map.of("deleted", id); }

    @GetMapping("/api/profile/{name}")
    @PreAuthorize("#name == authentication.name or hasRole('ADMIN')")
    Map<String, String> profile(@PathVariable String name) { return Map.of("profile", name); }

    private static Map<String, Object> info(String msg, Authentication a) {
        return Map.of("msg", msg, "user", a.getName(), "authorities", a.getAuthorities().toString());
    }
}
