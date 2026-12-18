package demo.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RolesSecurityTest {

    @BeforeAll
    static void dir() throws Exception {
        Files.createDirectories(Path.of("build"));
    }

    @Autowired MockMvc mvc;
    @Autowired UserRepository repo;
    @Autowired UserDetailsService uds;
    @Autowired PasswordEncoder enc;
    @Autowired RoleHierarchy hierarchy;

    // ---- public / 401 ----
    @Test void publicOpen() throws Exception {
        mvc.perform(get("/api/public")).andExpect(status().isOk()).andExpect(jsonPath("$.msg").value("public"));
    }

    @Test void anonymous401() throws Exception {
        for (String p : new String[] {"/api/user/hello", "/api/manager/hello", "/api/admin/hello",
                "/api/reports", "/api/profile/x"}) {
            mvc.perform(get(p)).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("Unauthorized"));
        }
        mvc.perform(delete("/api/reports/1")).andExpect(status().isUnauthorized());
    }

    @Test void badPassword401() throws Exception {
        mvc.perform(get("/api/user/hello").with(httpBasic("user", "wrong"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/user/hello").with(httpBasic("nobody", "x"))).andExpect(status().isUnauthorized());
    }

    // ---- real DB users via httpBasic ----
    @Test void basicUserMatrix() throws Exception {
        mvc.perform(get("/api/user/hello").with(httpBasic("user", "user123")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.user").value("user"));
        mvc.perform(get("/api/manager/hello").with(httpBasic("user", "user123"))).andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error").value("Forbidden"));
        mvc.perform(get("/api/admin/hello").with(httpBasic("user", "user123"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/reports").with(httpBasic("user", "user123"))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/reports/1").with(httpBasic("user", "user123"))).andExpect(status().isForbidden());
    }

    @Test void basicManagerMatrix() throws Exception {
        mvc.perform(get("/api/user/hello").with(httpBasic("manager", "manager123"))).andExpect(status().isOk());
        mvc.perform(get("/api/manager/hello").with(httpBasic("manager", "manager123"))).andExpect(status().isOk());
        mvc.perform(get("/api/admin/hello").with(httpBasic("manager", "manager123"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/reports").with(httpBasic("manager", "manager123"))).andExpect(status().isOk());
        mvc.perform(delete("/api/reports/1").with(httpBasic("manager", "manager123"))).andExpect(status().isForbidden());
    }

    @Test void basicAdminMatrix() throws Exception {
        mvc.perform(get("/api/user/hello").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
        mvc.perform(get("/api/manager/hello").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
        mvc.perform(get("/api/admin/hello").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
        mvc.perform(get("/api/reports").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
        mvc.perform(delete("/api/reports/7").with(httpBasic("admin", "admin123")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.deleted").value(7));
    }

    // ---- mock users: role hierarchy ----
    @Test @WithMockUser(roles = "USER")
    void mockUser() throws Exception {
        mvc.perform(get("/api/user/hello")).andExpect(status().isOk());
        mvc.perform(get("/api/manager/hello")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/hello")).andExpect(status().isForbidden());
        mvc.perform(get("/api/reports")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/reports/1")).andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles = "MANAGER")
    void mockManagerInheritsUser() throws Exception {
        mvc.perform(get("/api/user/hello")).andExpect(status().isOk());
        mvc.perform(get("/api/manager/hello")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/hello")).andExpect(status().isForbidden());
        mvc.perform(get("/api/reports")).andExpect(status().isOk());
        mvc.perform(delete("/api/reports/1")).andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void mockAdminInheritsAll() throws Exception {
        mvc.perform(get("/api/user/hello")).andExpect(status().isOk());
        mvc.perform(get("/api/manager/hello")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/hello")).andExpect(status().isOk());
        mvc.perform(get("/api/reports")).andExpect(status().isOk());
        mvc.perform(delete("/api/reports/1")).andExpect(status().isOk());
    }

    // ---- #name == authentication.name ----
    @Test @WithMockUser(username = "bob", roles = "USER")
    void profileOwn() throws Exception {
        mvc.perform(get("/api/profile/bob")).andExpect(status().isOk()).andExpect(jsonPath("$.profile").value("bob"));
        mvc.perform(get("/api/profile/alice")).andExpect(status().isForbidden());
    }

    @Test @WithMockUser(username = "root", roles = "ADMIN")
    void profileAdminAny() throws Exception {
        mvc.perform(get("/api/profile/alice")).andExpect(status().isOk());
    }

    // ---- config beans ----
    @Test void hierarchyReachable() {
        var reach = hierarchy.getReachableGrantedAuthorities(java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertThat(reach).extracting(Object::toString).contains("ROLE_ADMIN", "ROLE_MANAGER", "ROLE_USER");
        var mgr = hierarchy.getReachableGrantedAuthorities(java.util.List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));
        assertThat(mgr).extracting(Object::toString).containsExactlyInAnyOrder("ROLE_MANAGER", "ROLE_USER");
    }

    @Test void seedAndUserDetails() {
        assertThat(repo.findByUsername("admin")).isPresent();
        assertThat(repo.count()).isGreaterThanOrEqualTo(3);
        var d = uds.loadUserByUsername("manager");
        assertThat(d.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_MANAGER");
        assertThat(enc.matches("manager123", d.getPassword())).isTrue();
        org.junit.jupiter.api.Assertions.assertThrows(UsernameNotFoundException.class,
            () -> uds.loadUserByUsername("ghost"));
    }

    @Test void seedIsIdempotent() throws Exception {
        long before = repo.count();
        // re-run seeding via a second CommandLineRunner invocation
        new SecurityConfig().seed(repo, enc).run();
        assertThat(repo.count()).isEqualTo(before);
    }
}
