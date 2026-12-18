package demo.validation;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import(MessageSourceAutoConfiguration.class)
class UserControllerWebMvcTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UserRepository repo;

    private static AppUser user(String name, String email, Integer age) {
        var u = new AppUser();
        u.setName(name);
        u.setEmail(email);
        u.setAge(age);
        return u;
    }

    @Test
    void listReturnsUsers() throws Exception {
        when(repo.findAll()).thenReturn(List.of(user("Ann", "a@x.com", 20), user("Bob", "b@x.com", 30)));
        mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Ann"))
                .andExpect(jsonPath("$[1].email").value("b@x.com"));
    }

    @Test
    void createReturns201AndSaves() throws Exception {
        when(repo.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ann\",\"email\":\"a@x.com\",\"age\":25,\"password\":\"Passw0rd\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ann"))
                .andExpect(jsonPath("$.age").value(25));
        var captor = ArgumentCaptor.forClass(AppUser.class);
        verify(repo).save(captor.capture());
        org.assertj.core.api.Assertions.assertThat(captor.getValue().getEmail()).isEqualTo("a@x.com");
    }

    @Test
    void createInvalidReturnsEnglishProblemDetail() throws Exception {
        mvc.perform(post("/users").header("Accept-Language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bad\",\"age\":10,\"password\":\"weak\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.detail").value("4 field error(s)"))
                .andExpect(jsonPath("$.errors", hasSize(4)))
                .andExpect(jsonPath("$.errors[*].field",
                        containsInAnyOrder("name", "email", "age", "password")))
                .andExpect(jsonPath("$.errors[*].message", containsInAnyOrder(
                        "Name is required",
                        "Email must be a valid address",
                        "Age must be at least 18",
                        "Password must have 8+ chars, a digit and an upper-case letter")));
        verify(repo, never()).save(any());
    }

    @Test
    void createInvalidReturnsRussianProblemDetail() throws Exception {
        mvc.perform(post("/users").header("Accept-Language", "ru")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bad\",\"age\":10,\"password\":\"weak\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Ошибка валидации"))
                .andExpect(jsonPath("$.detail").value("Ошибок в полях: 4"))
                .andExpect(jsonPath("$.errors[*].message", containsInAnyOrder(
                        "Имя обязательно",
                        "Email должен быть корректным адресом",
                        "Возраст должен быть не менее 18",
                        "Пароль: минимум 8 символов, цифра и заглавная буква")));
    }

    @Test
    void createMissingPasswordReportsRequired() throws Exception {
        mvc.perform(post("/users").header("Accept-Language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ann\",\"email\":\"a@x.com\",\"age\":30}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("password"))
                .andExpect(jsonPath("$.errors[0].message").value("Password is required"));
    }

    @Test
    void unsupportedLanguageFallsBackToDefaultBundle() throws Exception {
        mvc.perform(post("/users").header("Accept-Language", "fr")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void updateChangesOnlyProvidedFields() throws Exception {
        var existing = user("Ann", "a@x.com", 20);
        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/users/1").contentType(MediaType.APPLICATION_JSON).content("{\"age\":40}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ann"))
                .andExpect(jsonPath("$.email").value("a@x.com"))
                .andExpect(jsonPath("$.age").value(40));
    }

    @Test
    void updateChangesAllFields() throws Exception {
        var existing = user("Ann", "a@x.com", 20);
        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/users/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Zed\",\"email\":\"z@x.com\",\"age\":50,\"password\":\"Passw0rd\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Zed"))
                .andExpect(jsonPath("$.email").value("z@x.com"))
                .andExpect(jsonPath("$.age").value(50));
    }

    @Test
    void updateUnknownIdReturns404() throws Exception {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(put("/users/99").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
        verify(repo, never()).save(any());
    }

    @Test
    void updateInvalidEmailReturns400WithoutRequiringName() throws Exception {
        mvc.perform(put("/users/1").header("Accept-Language", "ru")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bad\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andExpect(jsonPath("$.errors[0].message", startsWith("Email должен")));
    }
}
