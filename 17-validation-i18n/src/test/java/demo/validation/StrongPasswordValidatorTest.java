package demo.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StrongPasswordValidatorTest {

    private final StrongPasswordValidator validator = new StrongPasswordValidator();

    @Test
    void nullIsValid() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Passw0rd", "ABCDEFG1", "abcdefG1xyz", "Пароль12Ж", "12345678A"})
    void strongPasswordsAreValid(String pwd) {
        assertThat(validator.isValid(pwd, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "Pass0rd", "password1", "PASSWORD", "Password", "abcdefgh", "12345678", "Aa1"})
    void weakPasswordsAreInvalid(String pwd) {
        assertThat(validator.isValid(pwd, null)).isFalse();
    }

    @Test
    void exactlyEightCharsBoundary() {
        assertThat(validator.isValid("Abcdef1", null)).isFalse();
        assertThat(validator.isValid("Abcdefg1", null)).isTrue();
    }
}
