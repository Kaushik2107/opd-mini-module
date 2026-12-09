package com.example.opd.service;

import com.example.opd.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.*;
import com.example.opd.dto.PasswordChangeRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;

// Loads staff accounts for Spring Security.
@Service
public class UserService implements UserDetailsService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;

    // Receives the account repository.
    public UserService(UserRepository repository, PasswordEncoder encoder) { this.repository = repository; this.encoder = encoder; }

    // Supplies the stored hash for password verification.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var account = repository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        return User.withUsername(account.getUsername()).password(account.getPasswordHash()).roles("STAFF").build();
    }
    // Verifies the current password before saving a different encoded password.
    @Transactional
    public void changePassword(String username, PasswordChangeRequest request) {
        var account = repository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        if (!encoder.matches(request.currentPassword(), account.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        if (request.newPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must use at most 72 UTF-8 bytes");
        }
        if (encoder.matches(request.newPassword(), account.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a password different from the current one");
        }
        account.setPasswordHash(encoder.encode(request.newPassword()));
        repository.save(account);
    }
}
