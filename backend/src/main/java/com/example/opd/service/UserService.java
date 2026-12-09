package com.example.opd.service;

import com.example.opd.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.*;

// Loads staff accounts for Spring Security.
@Service
public class UserService implements UserDetailsService {
    private final UserRepository repository;

    // Receives the account repository.
    public UserService(UserRepository repository) { this.repository = repository; }

    // Supplies the stored hash for password verification.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var account = repository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        return User.withUsername(account.getUsername()).password(account.getPasswordHash()).roles("STAFF").build();
    }
}
