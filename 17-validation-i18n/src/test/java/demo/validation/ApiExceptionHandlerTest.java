package demo.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.ServletWebRequest;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler(messages());

    private static ResourceBundleMessageSource messages() {
        var ms = new ResourceBundleMessageSource();
        ms.setBasename("messages");
        ms.setDefaultEncoding("UTF-8");
        ms.setFallbackToSystemLocale(false);
        return ms;
    }

    @AfterEach
    void reset() {
        LocaleContextHolder.resetLocaleContext();
    }

    void sample(UserRequest r) {
    }

    private MethodArgumentNotValidException exception() throws Exception {
        Method m = getClass().getDeclaredMethod("sample", UserRequest.class);
        var br = new BeanPropertyBindingResult(new Object(), "userRequest");
        br.addError(new org.springframework.validation.FieldError("userRequest", "name", "Name is required"));
        br.addError(new org.springframework.validation.FieldError("userRequest", "age", "Too young"));
        return new MethodArgumentNotValidException(new MethodParameter(m, 0), br);
    }

    @SuppressWarnings("unchecked")
    private ProblemDetail handle(Locale locale) throws Exception {
        LocaleContextHolder.setLocale(locale);
        var resp = handler.handleMethodArgumentNotValid(exception(), new HttpHeaders(), HttpStatus.BAD_REQUEST,
                new ServletWebRequest(new MockHttpServletRequest()));
        assertThat(resp).isNotNull();
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        return (ProblemDetail) resp.getBody();
    }

    @Test
    @SuppressWarnings("unchecked")
    void englishProblemDetail() throws Exception {
        var pd = handle(Locale.ENGLISH);
        assertThat(pd.getStatus()).isEqualTo(400);
        assertThat(pd.getTitle()).isEqualTo("Validation failed");
        assertThat(pd.getDetail()).isEqualTo("2 field error(s)");
        var errors = (List<Map<String, String>>) pd.getProperties().get("errors");
        assertThat(errors).containsExactlyInAnyOrder(
                Map.of("field", "name", "message", "Name is required"),
                Map.of("field", "age", "message", "Too young"));
    }

    @Test
    void russianProblemDetail() throws Exception {
        var pd = handle(Locale.forLanguageTag("ru"));
        assertThat(pd.getTitle()).isEqualTo("Ошибка валидации");
        assertThat(pd.getDetail()).isEqualTo("Ошибок в полях: 2");
    }
}
