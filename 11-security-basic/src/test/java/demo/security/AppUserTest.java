package demo.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppUserTest {
    @Test
    void gettersAndDefaults() {
        AppUser u = new AppUser("a", "p");
        assertThat(u.getId()).isNull();
        assertThat(u.getUsername()).isEqualTo("a");
        assertThat(u.getPassword()).isEqualTo("p");
        assertThat(u.getRole()).isEqualTo("USER");
    }
}
