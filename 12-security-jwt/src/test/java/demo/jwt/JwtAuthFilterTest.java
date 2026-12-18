package demo.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JwtAuthFilterTest {
    private final JwtService jwt = mock(JwtService.class);
    private final JwtAuthFilter filter = new JwtAuthFilter(jwt);
    private final FilterChain chain = mock(FilterChain.class);
    private final MockHttpServletRequest req = new MockHttpServletRequest();
    private final MockHttpServletResponse res = new MockHttpServletResponse();

    @AfterEach
    void clear() { SecurityContextHolder.clearContext(); }

    @Test
    void validBearerTokenSetsAuthentication() throws Exception {
        req.addHeader("Authorization", "Bearer good");
        when(jwt.validate("good", "access")).thenReturn("alice");

        filter.doFilter(req, res, chain);

        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        assertThat(a).isNotNull();
        assertThat(a.getName()).isEqualTo("alice");
        assertThat(a.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_USER");
        verify(chain).doFilter(req, res);
    }

    @Test
    void invalidTokenLeavesContextEmptyAndContinues() throws Exception {
        req.addHeader("Authorization", "Bearer bad");
        when(jwt.validate("bad", "access")).thenThrow(new JwtException("bad"));

        filter.doFilter(req, res, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(req, res);
    }

    @Test
    void illegalArgumentIsAlsoSwallowed() throws Exception {
        req.addHeader("Authorization", "Bearer ");
        when(jwt.validate("", "access")).thenThrow(new IllegalArgumentException("empty"));

        filter.doFilter(req, res, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(req, res);
    }

    @Test
    void missingHeaderSkipsValidation() throws Exception {
        filter.doFilter(req, res, chain);

        verifyNoInteractions(jwt);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(req, res);
    }

    @Test
    void nonBearerHeaderSkipsValidation() throws Exception {
        req.addHeader("Authorization", "Basic abc");

        filter.doFilter(req, res, chain);

        verify(jwt, never()).validate("abc", "access");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(req, res);
    }
}
