package demo.validation;

import demo.validation.Groups.Create;
import demo.validation.Groups.Update;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserRequest(
        @NotBlank(groups = Create.class, message = "{user.name.required}") String name,
        @NotBlank(groups = Create.class, message = "{user.email.required}")
        @Email(groups = {Create.class, Update.class}, message = "{user.email.invalid}") String email,
        @Min(value = 18, groups = {Create.class, Update.class}, message = "{user.age.min}") Integer age,
        @NotNull(groups = Create.class, message = "{user.password.required}")
        @StrongPassword(groups = {Create.class, Update.class}) String password) {
}
