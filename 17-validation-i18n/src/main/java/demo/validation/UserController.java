package demo.validation;

import demo.validation.Groups.Create;
import demo.validation.Groups.Update;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository repo;

    public UserController(UserRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    List<AppUser> list() {
        return repo.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AppUser create(@Validated(Create.class) @RequestBody UserRequest req) {
        var u = new AppUser();
        u.setName(req.name());
        u.setEmail(req.email());
        u.setAge(req.age());
        return repo.save(u);
    }

    @PutMapping("/{id}")
    AppUser update(@PathVariable Long id, @Validated(Update.class) @RequestBody UserRequest req) {
        var u = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (req.name() != null) u.setName(req.name());
        if (req.email() != null) u.setEmail(req.email());
        if (req.age() != null) u.setAge(req.age());
        return repo.save(u);
    }
}
