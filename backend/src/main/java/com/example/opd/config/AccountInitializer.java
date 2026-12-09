package com.example.opd.config;

import com.example.opd.entity.AppUser;
import com.example.opd.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Creates the first staff account for the assignment demo.
@Component
public class AccountInitializer implements CommandLineRunner {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    // Receives the repository and first-run credentials.
    public AccountInitializer(UserRepository repository, PasswordEncoder encoder,
            @Value("${OPD_USERNAME:admin}") String username,
            @Value("${OPD_PASSWORD:Admin@123}") String password) {
        this.repository = repository;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    // Adds an account only when the user table is empty.
    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            if (username.isBlank() || password.length() < 8 || password.length() > 72) {
                throw new IllegalArgumentException("Use a username and an 8-72 character OPD_PASSWORD");
            }
            AppUser account = new AppUser();
            account.setUsername(username);
            account.setPasswordHash(encoder.encode(password));
            repository.save(account);
        }
    }
}
