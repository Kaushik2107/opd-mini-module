package com.example.opd;

import com.example.opd.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Checks real password login, cookie CSRF protection and logout.
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:opdtest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "OPD_USERNAME=teststaff", "OPD_PASSWORD=TestPass123!"
})
@AutoConfigureMockMvc
class AuthFlowTest {
    @Autowired private MockMvc mvc;
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder encoder;

    // Keeps all patient and appointment reads private before sign-in.
    @Test
    void anonymousRequestsAreBlocked() throws Exception {
        mvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/patients/page")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/doctors")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/appointments")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/patients/1/consultations")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").param("username", "teststaff").param("password", "TestPass123!"))
            .andExpect(status().isForbidden());
    }

    // Uses actual cookies and headers rather than a mocked login.
    @Test
    void loginAndLogoutProtectTheFullSession() throws Exception {
        String hash = users.findByUsername("teststaff").orElseThrow().getPasswordHash();
        assertNotEquals("TestPass123!", hash);
        assertTrue(encoder.matches("TestPass123!", hash));

        Cookie token = mvc.perform(get("/api/auth/session"))
            .andExpect(jsonPath("$.authenticated").value(false))
            .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(token);
        mvc.perform(post("/api/auth/login").cookie(token).header("X-XSRF-TOKEN", token.getValue())
            .param("username", "teststaff").param("password", "wrong"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Incorrect username or password"));

        var login = mvc.perform(post("/api/auth/login").cookie(token).header("X-XSRF-TOKEN", token.getValue())
            .param("username", "teststaff").param("password", "TestPass123!"))
            .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/api/patients").session(session)).andExpect(status().isOk());

        Cookie freshToken = mvc.perform(get("/api/auth/session").session(session))
            .andExpect(jsonPath("$.authenticated").value(true))
            .andExpect(jsonPath("$.username").value("teststaff"))
            .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(freshToken);
        String patient = "{\"name\":\"Login Test\",\"gender\":\"Other\",\"age\":30,\"phone\":\"9000000000\"}";
        mvc.perform(post("/api/patients").session(session).contentType(MediaType.APPLICATION_JSON).content(patient))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/patients").session(session).cookie(freshToken)
            .header("X-XSRF-TOKEN", freshToken.getValue()).contentType(MediaType.APPLICATION_JSON).content(patient))
            .andExpect(status().isCreated());

        mvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/logout").session(session).cookie(freshToken).header("X-XSRF-TOKEN", freshToken.getValue()))
            .andExpect(status().isOk());
        assertTrue(session.isInvalid());
        mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());
    }
}
