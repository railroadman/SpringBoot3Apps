package demo.acl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

class DataSeederTest {

    UserRepository users = mock(UserRepository.class);
    DocumentRepository docs = mock(DocumentRepository.class);
    PasswordEncoder encoder = mock(PasswordEncoder.class);
    DataSeeder seeder = new DataSeeder(users, docs, encoder);

    @Test
    void seedsWhenEmpty() {
        when(users.count()).thenReturn(0L);
        when(encoder.encode("pass")).thenReturn("enc");
        seeder.run();
        var uc = ArgumentCaptor.forClass(AppUser.class);
        verify(users, times(3)).save(uc.capture());
        assertThat(uc.getAllValues()).extracting(AppUser::getUsername).containsExactly("alice", "bob", "admin");
        assertThat(uc.getAllValues()).extracting(AppUser::getPassword).containsOnly("enc");
        assertThat(uc.getAllValues()).extracting(AppUser::getRole).containsExactly("USER", "USER", "ADMIN");
        verify(docs, times(3)).save(any(Document.class));
    }

    @Test
    void skipsWhenUsersExist() {
        when(users.count()).thenReturn(1L);
        seeder.run();
        verify(users, never()).save(any());
        verify(docs, never()).save(any());
    }
}
