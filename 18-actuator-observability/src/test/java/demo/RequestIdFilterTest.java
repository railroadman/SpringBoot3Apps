package demo;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequestIdFilterTest {
    private final RequestIdFilter filter = new RequestIdFilter();

    @Test
    void usesIncomingHeaderAndClearsMdc() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader(RequestIdFilter.HEADER, "abc");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicReference<String> seen = new AtomicReference<>();
        FilterChain chain = (rq, rs) -> seen.set(MDC.get("requestId"));

        filter.doFilter(req, res, chain);

        assertThat(seen.get()).isEqualTo("abc");
        assertThat(res.getHeader(RequestIdFilter.HEADER)).isEqualTo("abc");
        assertThat(MDC.get("requestId")).isNull();
    }

    @Test
    void generatesIdWhenHeaderMissingOrBlank() throws Exception {
        for (String value : new String[] {null, "  "}) {
            MockHttpServletRequest req = new MockHttpServletRequest();
            if (value != null) req.addHeader(RequestIdFilter.HEADER, value);
            MockHttpServletResponse res = new MockHttpServletResponse();

            filter.doFilter(req, res, new MockFilterChain());

            assertThat(res.getHeader(RequestIdFilter.HEADER)).hasSize(8);
            assertThat(MDC.get("requestId")).isNull();
        }
    }

    @Test
    void clearsMdcWhenChainThrows() {
        FilterChain chain = (rq, rs) -> { throw new java.io.IOException("fail"); };

        assertThatThrownBy(() -> filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), chain))
                .isInstanceOf(java.io.IOException.class);
        assertThat(MDC.get("requestId")).isNull();
    }
}
