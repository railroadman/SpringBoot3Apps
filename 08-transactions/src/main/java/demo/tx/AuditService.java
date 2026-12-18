package demo.tx;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditRepository repo;

    public AuditService(AuditRepository repo) {
        this.repo = repo;
    }

    /** Own transaction (separate connection): survives rollback of the caller. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logNew(String msg) {
        repo.save(new AuditLog(msg));
    }

    /** Joins the caller's transaction: rolled back together with it. */
    @Transactional(propagation = Propagation.REQUIRED)
    public void logRequired(String msg) {
        repo.save(new AuditLog(msg));
    }
}
