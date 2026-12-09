package com.example.opd.repository;

import com.example.opd.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Handles staff account database access.
public interface UserRepository extends JpaRepository<AppUser, Long> {
    // Finds the account used during sign-in.
    Optional<AppUser> findByUsername(String username);
}
