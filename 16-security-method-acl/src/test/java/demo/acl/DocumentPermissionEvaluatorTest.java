package demo.acl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

class DocumentPermissionEvaluatorTest {

    DocumentRepository repo;
    DocumentPermissionEvaluator evaluator;

    @BeforeEach
    void setUp() {
        repo = mock(DocumentRepository.class);
        evaluator = new DocumentPermissionEvaluator(repo);
    }

    private static Authentication user(String name, String role) {
        var a = new TestingAuthenticationToken(name, "pw", role);
        a.setAuthenticated(true);
        return a;
    }

    private static Document doc(String owner, boolean shared) {
        return new Document("t", "c", owner, shared);
    }

    @Test
    void ownerCanReadAndWritePrivate() {
        var d = doc("alice", false);
        var a = user("alice", "ROLE_USER");
        assertThat(evaluator.hasPermission(a, d, "read")).isTrue();
        assertThat(evaluator.hasPermission(a, d, "write")).isTrue();
    }

    @Test
    void otherCannotTouchPrivate() {
        var d = doc("alice", false);
        var a = user("bob", "ROLE_USER");
        assertThat(evaluator.hasPermission(a, d, "read")).isFalse();
        assertThat(evaluator.hasPermission(a, d, "write")).isFalse();
    }

    @Test
    void otherReadsSharedButCannotWrite() {
        var d = doc("alice", true);
        var a = user("bob", "ROLE_USER");
        assertThat(evaluator.hasPermission(a, d, "read")).isTrue();
        assertThat(evaluator.hasPermission(a, d, "write")).isFalse();
    }

    @Test
    void adminCanReadAndWriteAnything() {
        var d = doc("alice", false);
        var a = user("root", "ROLE_ADMIN");
        assertThat(evaluator.hasPermission(a, d, "read")).isTrue();
        assertThat(evaluator.hasPermission(a, d, "write")).isTrue();
    }

    @Test
    void unknownPermissionDenied() {
        assertThat(evaluator.hasPermission(user("alice", "ROLE_USER"), doc("alice", true), "delete")).isFalse();
    }

    @Test
    void nullOrUnauthenticatedDenied() {
        var d = doc("alice", true);
        assertThat(evaluator.hasPermission(null, d, "read")).isFalse();
        var anon = new TestingAuthenticationToken("alice", "pw", "ROLE_USER");
        anon.setAuthenticated(false);
        assertThat(evaluator.hasPermission(anon, d, "read")).isFalse();
    }

    @Test
    void nonDocumentTargetDenied() {
        assertThat(evaluator.hasPermission(user("alice", "ROLE_USER"), "not a doc", "read")).isFalse();
    }

    @Test
    void byIdLooksUpDocument() {
        when(repo.findById(1L)).thenReturn(Optional.of(doc("alice", false)));
        assertThat(evaluator.hasPermission(user("alice", "ROLE_USER"), 1L, "Document", "write")).isTrue();
        assertThat(evaluator.hasPermission(user("bob", "ROLE_USER"), 1L, "Document", "write")).isFalse();
        assertThat(evaluator.hasPermission(user("bob", "ROLE_USER"), Integer.valueOf(1), "Document", "read")).isFalse();
    }

    @Test
    void byIdMissingDocumentDenied() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThat(evaluator.hasPermission(user("admin", "ROLE_ADMIN"), 99L, "Document", "read")).isFalse();
    }

    @Test
    void byIdWrongTypeOrIdDenied() {
        var a = user("admin", "ROLE_ADMIN");
        assertThat(evaluator.hasPermission(a, 1L, "Other", "read")).isFalse();
        assertThat(evaluator.hasPermission(a, "1", "Document", "read")).isFalse();
    }
}
