package com.example.jwt;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_user")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password; // BCrypt hash
    private String scopes;   // space separated, e.g. "read write"

    protected AppUser() {}

    public AppUser(String username, String password, String scopes) {
        this.username = username;
        this.password = password;
        this.scopes = scopes;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getScopes() { return scopes; }
}
