package demo.reactive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

class GlobalErrorHandlerTest {

    private final GlobalErrorHandler handler = new GlobalErrorHandler();

    @Test
    void notFoundIs404() {
        ProblemDetail pd = handler.notFound(new ProductNotFoundException(7L));
        assertEquals(404, pd.getStatus());
        assertEquals("Product 7 not found", pd.getDetail());
    }

    @Test
    void illegalArgumentIs400() {
        ProblemDetail pd = handler.badRequest(new IllegalArgumentException("bad"));
        assertEquals(400, pd.getStatus());
        assertEquals("bad", pd.getDetail());
    }

    @Test
    void otherIs500() {
        ProblemDetail pd = handler.other(new RuntimeException("secret"));
        assertEquals(500, pd.getStatus());
        assertEquals("Unexpected error", pd.getDetail());
    }
}
