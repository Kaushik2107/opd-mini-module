package com.example.opd.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

// Lets Angular check the current login and obtain its CSRF cookie.
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // Checks the session and creates a fresh token after login or logout.
    @GetMapping("/session")
    public Map<String, Object> session(Authentication authentication, CsrfToken csrfToken) {
        csrfToken.getToken();
        boolean signedIn = authentication != null && authentication.isAuthenticated();
        return Map.of("authenticated", signedIn, "username", signedIn ? authentication.getName() : "");
    }
}
