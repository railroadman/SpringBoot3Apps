package demo.acl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class DocumentServiceTest {

    DocumentRepository repo;
    DocumentService service;

    @BeforeEach
    void setUp() {
        repo = mock(DocumentRepository.class);
        service = new DocumentService(repo);
    }

    @Test
    void listReturnsAll() {
        var docs = List.of(new Document("a", "b", "alice", false));
        when(repo.findAll()).thenReturn(docs);
        assertThat(service.list()).isEqualTo(docs);
    }

    @Test
    void getReturnsDocument() {
        var d = new Document("a", "b", "alice", false);
        when(repo.findById(1L)).thenReturn(Optional.of(d));
        assertThat(service.get(1L)).isSameAs(d);
    }

    @Test
    void getMissingThrowsNotFound() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(1L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void createSavesWithOwner() {
        when(repo.save(any(Document.class))).thenAnswer(i -> i.getArgument(0));
        var d = service.create("t", "c", true, "alice");
        assertThat(d.getTitle()).isEqualTo("t");
        assertThat(d.getContent()).isEqualTo("c");
        assertThat(d.getOwner()).isEqualTo("alice");
        assertThat(d.isShared()).isTrue();
    }

    @Test
    void updateChangesFields() {
        var d = new Document("a", "b", "alice", false);
        when(repo.findById(1L)).thenReturn(Optional.of(d));
        when(repo.save(d)).thenReturn(d);
        var r = service.update(1L, "t2", "c2", true);
        assertThat(r.getTitle()).isEqualTo("t2");
        assertThat(r.getContent()).isEqualTo("c2");
        assertThat(r.isShared()).isTrue();
        verify(repo).save(d);
    }

    @Test
    void updateMissingThrowsNotFound() {
        when(repo.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(5L, "t", "c", false))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void deleteDelegates() {
        service.delete(3L);
        verify(repo).deleteById(3L);
    }
}
