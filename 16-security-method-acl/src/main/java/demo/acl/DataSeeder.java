package demo.acl;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final DocumentRepository docs;
    private final PasswordEncoder encoder;

    DataSeeder(UserRepository users, DocumentRepository docs, PasswordEncoder encoder) {
        this.users = users;
        this.docs = docs;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        users.save(new AppUser("alice", encoder.encode("pass"), "USER"));
        users.save(new AppUser("bob", encoder.encode("pass"), "USER"));
        users.save(new AppUser("admin", encoder.encode("pass"), "ADMIN"));
        docs.save(new Document("Alice private", "alice secret", "alice", false));
        docs.save(new Document("Alice shared", "alice public notes", "alice", true));
        docs.save(new Document("Bob private", "bob secret", "bob", false));
    }
}
