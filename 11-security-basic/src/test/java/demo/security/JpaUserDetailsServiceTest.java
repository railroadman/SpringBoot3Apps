package demo.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaUserDetailsServiceTest {

    @Mock UserRepository users;
    @InjectMocks JpaUserDetailsService service;

    @Test
    void loadsExistingUser() {
        when(users.findByUsername("bob")).thenReturn(Optional.of(new AppUser("bob", "hash")));
        UserDetails d = service.loadUserByUsername("bob");
        assertThat(d.getUsername()).isEqualTo("bob");
        assertThat(d.getPassword()).isEqualTo("hash");
        assertThat(d.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_USER");
    }

    @Test
    void throwsWhenMissing() {
        when(users.findByUsername("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.loadUserByUsername("x"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
