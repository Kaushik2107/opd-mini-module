package com.example.opd.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Protects OPD data using a normal server-side login session.
@Configuration
public class SecurityConfig {
    // Hashes passwords instead of saving plain text.
    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    // Configures login, logout and CSRF protection for Angular.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setCookieCustomizer(cookie -> cookie.sameSite("Lax"));
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/session", "/api/auth/login", "/error").permitAll()
                .anyRequest().authenticated())
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepository)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .requestCache(cache -> cache.disable())
            .formLogin(login -> login
                .loginProcessingUrl("/api/auth/login")
                .successHandler((request, response, authentication) -> reply(response, 200, "Signed in"))
                .failureHandler((request, response, exception) -> reply(response, 401, "Incorrect username or password")))
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) -> reply(response, 200, "Signed out")))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, exception) -> reply(response, 401, "Please sign in to continue"))
                .accessDeniedHandler((request, response, exception) -> reply(response, 403, "Request could not be verified. Refresh the page and try again.")));
        return http.build();
    }

    // Returns a short JSON response instead of a login redirect.
    private void reply(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
