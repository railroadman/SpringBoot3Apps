package demo.tx;

import jakarta.persistence.*;

@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String owner;
    private long balance;

    protected Account() {}

    public Account(String owner, long balance) {
        this.owner = owner;
        this.balance = balance;
    }

    public Long getId() { return id; }
    public String getOwner() { return owner; }
    public long getBalance() { return balance; }
    public void setBalance(long balance) { this.balance = balance; }
}
