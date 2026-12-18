package demo.acl;

import java.io.Serializable;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Backs hasPermission(...) in SpEL. Permissions: "read", "write". */
@Component
public class DocumentPermissionEvaluator implements PermissionEvaluator {

    private final DocumentRepository documents;

    public DocumentPermissionEvaluator(DocumentRepository documents) {
        this.documents = documents;
    }

    // hasPermission(returnObject, 'read') / hasPermission(filterObject, 'read')
    @Override
    public boolean hasPermission(Authentication auth, Object target, Object permission) {
        return target instanceof Document d && check(auth, d, String.valueOf(permission));
    }

    // hasPermission(#id, 'Document', 'write')
    @Override
    public boolean hasPermission(Authentication auth, Serializable id, String type, Object permission) {
        if (!"Document".equals(type) || !(id instanceof Number n)) return false;
        return documents.findById(n.longValue())
                .map(d -> check(auth, d, String.valueOf(permission)))
                .orElse(false);
    }

    private boolean check(Authentication auth, Document d, String permission) {
        if (auth == null || !auth.isAuthenticated()) return false;
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean owner = d.getOwner().equals(auth.getName());
        return switch (permission) {
            case "read" -> admin || owner || d.isShared();
            case "write" -> admin || owner;
            default -> false;
        };
    }
}
