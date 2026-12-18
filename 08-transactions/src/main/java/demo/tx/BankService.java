package demo.tx;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankService {

    private final AccountRepository accounts;
    private final AuditRepository auditRepo;
    private final AuditService audit;

    public BankService(AccountRepository accounts, AuditRepository auditRepo, AuditService audit) {
        this.accounts = accounts;
        this.auditRepo = auditRepo;
        this.audit = audit;
    }

    /** 1. Default: RuntimeException -> rollback of debit+credit. SQLite supports only SERIALIZABLE. */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void transfer(String from, String to, long amount, boolean fail) {
        move(from, to, amount);
        if (fail) throw new IllegalStateException("simulated failure after debit/credit");
    }

    /** 2. Checked exception, no rollbackFor -> COMMITS despite the exception (pitfall). */
    @Transactional
    public void transferCheckedNoRollback(String from, String to, long amount) throws TransferFailedException {
        move(from, to, amount);
        throw new TransferFailedException("checked failure");
    }

    /** 3. Checked exception with rollbackFor -> rolled back. */
    @Transactional(rollbackFor = TransferFailedException.class)
    public void transferCheckedRollback(String from, String to, long amount) throws TransferFailedException {
        move(from, to, amount);
        throw new TransferFailedException("checked failure");
    }

    /**
     * 4. REQUIRES_NEW audit written FIRST (before this tx touches the DB), so it commits
     * independently and stays even though the transfer rolls back.
     * (Called first because SQLite allows one writer: see README.)
     */
    @Transactional
    public void transferAudited(String from, String to, long amount, boolean fail) {
        audit.logNew("attempt " + from + "->" + to + " " + amount);
        move(from, to, amount);
        if (fail) throw new IllegalStateException("simulated failure");
    }

    /** 5. Same, but audit joins the outer tx (REQUIRED) -> audit rolled back too. */
    @Transactional
    public void transferAuditedRequired(String from, String to, long amount, boolean fail) {
        audit.logRequired("attempt " + from + "->" + to + " " + amount);
        move(from, to, amount);
        if (fail) throw new IllegalStateException("simulated failure");
    }

    /** 6. Self-invocation pitfall: this.auditInternal() bypasses the proxy, REQUIRES_NEW is ignored. */
    @Transactional
    public void transferSelfInvocation(String from, String to, long amount, boolean fail) {
        auditInternal("self-invocation attempt " + from + "->" + to + " " + amount);
        move(from, to, amount);
        if (fail) throw new IllegalStateException("simulated failure");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void auditInternal(String msg) {
        auditRepo.save(new AuditLog(msg));
    }

    @Transactional(readOnly = true)
    public List<Account> accounts() {
        return accounts.findAll();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> auditLog() {
        return auditRepo.findAll();
    }

    private void move(String from, String to, long amount) {
        Account a = accounts.findByOwner(from).orElseThrow(() -> new IllegalArgumentException("no account " + from));
        Account b = accounts.findByOwner(to).orElseThrow(() -> new IllegalArgumentException("no account " + to));
        if (a.getBalance() < amount) throw new InsufficientFundsException(from + " has " + a.getBalance());
        a.setBalance(a.getBalance() - amount);
        b.setBalance(b.getBalance() + amount);
        accounts.saveAndFlush(a);
        accounts.saveAndFlush(b);
    }
}
