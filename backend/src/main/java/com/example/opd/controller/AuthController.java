package com.example.opd.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import com.example.opd.dto.PasswordChangeRequest;
import com.example.opd.service.UserService;
import jakarta.validation.Valid;
import jakarta.servlet.http.*;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

// Lets Angular check the current login and obtain its CSRF cookie.
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService users;
    // Receives the account service.
    public AuthController(UserService users) { this.users = users; }
    // Checks the session and creates a fresh token after login or logout.
    @GetMapping("/session")
    public Map<String, Object> session(Authentication authentication, CsrfToken csrfToken) {
        csrfToken.getToken();
        boolean signedIn = authentication != null && authentication.isAuthenticated();
        return Map.of("authenticated", signedIn, "username", signedIn ? authentication.getName() : "");
    }
    // Changes the password and ends this browser's current session.
    @PostMapping("/password")
    public Map<String, String> changePassword(@Valid @RequestBody PasswordChangeRequest input, Authentication authentication,
            HttpServletRequest request, HttpServletResponse response) {
        users.changePassword(authentication.getName(), input);
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        CookieCsrfTokenRepository.withHttpOnlyFalse().saveToken(null, request, response);
        Cookie cookie = new Cookie("JSESSIONID", "");
        cookie.setPath("/"); cookie.setHttpOnly(true); cookie.setMaxAge(0);
        response.addCookie(cookie);
        return Map.of("message", "Password changed. Please sign in again.");
    }
}
