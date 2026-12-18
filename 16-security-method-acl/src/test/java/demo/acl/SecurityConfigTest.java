package demo.acl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class SecurityConfigTest {

    SecurityConfig config = new SecurityConfig();
    UserRepository users = mock(UserRepository.class);

    @Test
    void userDetailsMapsUserAndRole() {
        when(users.findByUsername("admin")).thenReturn(Optional.of(new AppUser("admin", "{noop}pw", "ADMIN")));
        var ud = config.userDetailsService(users).loadUserByUsername("admin");
        assertThat(ud.getUsername()).isEqualTo("admin");
        assertThat(ud.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_ADMIN");
    }

    @Test
    void unknownUserThrows() {
        when(users.findByUsername("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> config.userDetailsService(users).loadUserByUsername("x"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void passwordEncoderMatches() {
        var enc = config.passwordEncoder();
        assertThat(enc.matches("pass", enc.encode("pass"))).isTrue();
    }

    @Test
    void expressionHandlerBuilt() {
        var h = SecurityConfig.methodSecurityExpressionHandler(
                new DocumentPermissionEvaluator(mock(DocumentRepository.class)));
        assertThat(h).isNotNull();
    }
}
