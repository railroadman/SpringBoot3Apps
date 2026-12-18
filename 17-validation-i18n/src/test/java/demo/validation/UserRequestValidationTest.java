package demo.validation;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class UserRequestValidationTest {

    private static jakarta.validation.ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    private static Set<String> props(Set<ConstraintViolation<UserRequest>> v) {
        return v.stream().map(c -> c.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    @Test
    void createRequiresAllFields() {
        var v = validator.validate(new UserRequest(null, null, null, null), Groups.Create.class);
        assertThat(props(v)).containsExactlyInAnyOrder("name", "email", "password");
    }

    @Test
    void createWithBlankNameAndEmail() {
        var v = validator.validate(new UserRequest(" ", "", 30, "Passw0rd"), Groups.Create.class);
        assertThat(props(v)).containsExactlyInAnyOrder("name", "email");
    }

    @Test
    void createValidHasNoViolations() {
        var v = validator.validate(new UserRequest("Bob", "bob@x.com", 18, "Passw0rd"), Groups.Create.class);
        assertThat(v).isEmpty();
    }

    @Test
    void createChecksEmailAgeAndPassword() {
        var v = validator.validate(new UserRequest("Bob", "bad", 17, "weak"), Groups.Create.class);
        assertThat(props(v)).containsExactlyInAnyOrder("email", "age", "password");
    }

    @Test
    void updateAllowsMissingFields() {
        var v = validator.validate(new UserRequest(null, null, null, null), Groups.Update.class);
        assertThat(v).isEmpty();
    }

    @Test
    void updateStillValidatesPresentFields() {
        var v = validator.validate(new UserRequest(null, "bad", 5, "weak"), Groups.Update.class);
        assertThat(props(v)).containsExactlyInAnyOrder("email", "age", "password");
    }

    @Test
    void updateDoesNotRequireNameWhenBlank() {
        var v = validator.validate(new UserRequest("", null, null, null), Groups.Update.class);
        assertThat(v).isEmpty();
    }

    @Test
    void messageTemplatesAreKeys() {
        var v = validator.validate(new UserRequest("Bob", "bad", 30, "Passw0rd"), Groups.Create.class);
        assertThat(v).extracting(ConstraintViolation::getMessageTemplate).containsExactly("{user.email.invalid}");
    }
}
