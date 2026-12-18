package demo.acl;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/documents")
public class DocumentController {

    record DocRequest(String title, String content, boolean shared) {}

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @GetMapping
    List<Document> list() { return service.list(); }

    @GetMapping("/{id}")
    Document get(@PathVariable Long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Document create(@RequestBody DocRequest r, Principal p) {
        return service.create(r.title(), r.content(), r.shared(), p.getName());
    }

    @PutMapping("/{id}")
    Document update(@PathVariable Long id, @RequestBody DocRequest r) {
        return service.update(id, r.title(), r.content(), r.shared());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) { service.delete(id); }
}
