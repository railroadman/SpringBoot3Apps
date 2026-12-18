package com.example.oauth;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class AppUserTest {

    @Test
    void gettersReturnSetValues() {
        AppUser u = new AppUser();
        Instant now = Instant.now();
        u.setProvider("p");
        u.setProviderId("pid");
        u.setName("n");
        u.setEmail("e");
        u.setAvatarUrl("a");
        u.setLastLogin(now);

        assertThat(u.getId()).isNull();
        assertThat(u.getProvider()).isEqualTo("p");
        assertThat(u.getProviderId()).isEqualTo("pid");
        assertThat(u.getName()).isEqualTo("n");
        assertThat(u.getEmail()).isEqualTo("e");
        assertThat(u.getAvatarUrl()).isEqualTo("a");
        assertThat(u.getLastLogin()).isEqualTo(now);
    }
}
