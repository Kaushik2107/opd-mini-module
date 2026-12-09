package com.example.opd.entity;

import jakarta.persistence.*;

// Stores a staff username and a hashed password.
@Entity
@Table(name = "app_users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String username;
    @Column(nullable = false)
    private String passwordHash;

    // Returns the username.
    public String getUsername() { return username; }
    // Sets the username.
    public void setUsername(String username) { this.username = username; }
    // Returns the saved password hash.
    public String getPasswordHash() { return passwordHash; }
    // Sets the encoded password.
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
