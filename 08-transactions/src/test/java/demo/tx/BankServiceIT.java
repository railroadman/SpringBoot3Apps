package demo.tx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;

@SpringBootTest
class BankServiceIT {

    @DynamicPropertySource
    static void db(DynamicPropertyRegistry r) {
        File dir = new File("build");
        dir.mkdirs();
        String file = new File(dir, "test-tx-" + UUID.randomUUID() + ".db").getPath().replace('\\', '/');
        r.add("spring.datasource.url", () -> "jdbc:sqlite:" + file + "?journal_mode=WAL&busy_timeout=5000");
    }

    @Autowired BankService bank;
    @Autowired AccountRepository accounts;
    @Autowired AuditRepository auditRepo;

    @BeforeEach
    void reset() {
        auditRepo.deleteAll();
        accounts.deleteAll();
        accounts.save(new Account("alice", 100));
        accounts.save(new Account("bob", 50));
    }

    private long balance(String owner) {
        return accounts.findByOwner(owner).orElseThrow().getBalance();
    }

    @Test
    void transferCommits() {
        bank.transfer("alice", "bob", 30, false);
        assertThat(balance("alice")).isEqualTo(70);
        assertThat(balance("bob")).isEqualTo(80);
        assertThat(bank.accounts()).hasSize(2);
    }

    @Test
    void transferFailRollsBack() {
        assertThatThrownBy(() -> bank.transfer("alice", "bob", 30, true)).isInstanceOf(IllegalStateException.class);
        assertThat(balance("alice")).isEqualTo(100);
        assertThat(balance("bob")).isEqualTo(50);
    }

    @Test
    void insufficientFunds() {
        assertThatThrownBy(() -> bank.transfer("alice", "bob", 1000, false))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void unknownAccount() {
        assertThatThrownBy(() -> bank.transfer("nobody", "bob", 1, false))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("nobody");
        assertThatThrownBy(() -> bank.transfer("alice", "ghost", 1, false))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("ghost");
    }

    @Test
    void checkedWithoutRollbackCommits() {
        assertThatThrownBy(() -> bank.transferCheckedNoRollback("alice", "bob", 10))
                .isInstanceOf(TransferFailedException.class);
        assertThat(balance("alice")).isEqualTo(90);
    }

    @Test
    void checkedWithRollbackRollsBack() {
        assertThatThrownBy(() -> bank.transferCheckedRollback("alice", "bob", 10))
                .isInstanceOf(TransferFailedException.class);
        assertThat(balance("alice")).isEqualTo(100);
    }

    @Test
    void auditedRequiresNewSurvivesRollback() {
        assertThatThrownBy(() -> bank.transferAudited("alice", "bob", 10, true))
                .isInstanceOf(IllegalStateException.class);
        assertThat(balance("alice")).isEqualTo(100);
        assertThat(bank.auditLog()).hasSize(1);
    }

    @Test
    void auditedSuccess() {
        bank.transferAudited("alice", "bob", 10, false);
        assertThat(balance("alice")).isEqualTo(90);
        assertThat(bank.auditLog()).hasSize(1);
    }

    @Test
    void auditedRequiredRollsBackAudit() {
        assertThatThrownBy(() -> bank.transferAuditedRequired("alice", "bob", 10, true))
                .isInstanceOf(IllegalStateException.class);
        assertThat(bank.auditLog()).isEmpty();
        bank.transferAuditedRequired("alice", "bob", 10, false);
        assertThat(bank.auditLog()).hasSize(1);
    }

    @Test
    void selfInvocationRollsBackAudit() {
        assertThatThrownBy(() -> bank.transferSelfInvocation("alice", "bob", 10, true))
                .isInstanceOf(IllegalStateException.class);
        assertThat(bank.auditLog()).isEmpty();
        bank.transferSelfInvocation("alice", "bob", 10, false);
        assertThat(bank.auditLog()).hasSize(1);
    }

    @Test
    void auditInternalSaves() {
        bank.auditInternal("direct");
        assertThat(bank.auditLog()).extracting(AuditLog::getMessage).containsExactly("direct");
        assertThat(bank.auditLog().get(0).getId()).isNotNull();
        assertThat(accounts.findByOwner("alice").orElseThrow().getId()).isNotNull();
    }
}
