package demo.acl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentService {

    private final DocumentRepository repo;

    public DocumentService(DocumentRepository repo) {
        this.repo = repo;
    }

    /** Only documents the caller may read are returned. */
    @PostFilter("hasPermission(filterObject, 'read')")
    public List<Document> list() {
        return repo.findAll();
    }

    /** Loaded first, then checked against the returned object. */
    @PostAuthorize("hasPermission(returnObject, 'read')")
    public Document get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Document create(String title, String content, boolean shared, String owner) {
        return repo.save(new Document(title, content, owner, shared));
    }

    @PreAuthorize("hasPermission(#id, 'Document', 'write')")
    public Document update(Long id, String title, String content, boolean shared) {
        Document d = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        d.setTitle(title);
        d.setContent(content);
        d.setShared(shared);
        return repo.save(d);
    }

    @PreAuthorize("hasPermission(#id, 'Document', 'write')")
    public void delete(Long id) {
        repo.deleteById(id);
    }
}
