package com.example.opd;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Checks password replacement against a separate disposable test account.
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:passwordtest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "OPD_USERNAME=passwordstaff", "OPD_PASSWORD=OldTest123!"
})
@AutoConfigureMockMvc
class PasswordChangeTest {
    @Autowired private MockMvc mvc;

    // Confirms the old password stops working and the current session ends.
    @Test
    void passwordChangeRequiresCurrentPasswordAndSignsOut() throws Exception {
        Cookie token = mvc.perform(get("/api/auth/session")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(token);
        var login = mvc.perform(post("/api/auth/login").cookie(token).header("X-XSRF-TOKEN", token.getValue())
            .param("username", "passwordstaff").param("password", "OldTest123!"))
            .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        Cookie fresh = mvc.perform(get("/api/auth/session").session(session)).andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(fresh);
        mvc.perform(post("/api/auth/password").session(session).cookie(fresh).header("X-XSRF-TOKEN", fresh.getValue())
            .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"wrong\",\"newPassword\":\"NewTest123!\"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/password").session(session).cookie(fresh).header("X-XSRF-TOKEN", fresh.getValue())
            .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"OldTest123!\",\"newPassword\":\"short\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.newPassword").exists());
        mvc.perform(post("/api/auth/password").session(session).cookie(fresh).header("X-XSRF-TOKEN", fresh.getValue())
            .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"OldTest123!\",\"newPassword\":\"NewTest123!\"}"))
            .andExpect(status().isOk());
        assertTrue(session.isInvalid());
        Cookie next = mvc.perform(get("/api/auth/session")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(next);
        mvc.perform(post("/api/auth/login").cookie(next).header("X-XSRF-TOKEN", next.getValue())
            .param("username", "passwordstaff").param("password", "OldTest123!"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").cookie(next).header("X-XSRF-TOKEN", next.getValue())
            .param("username", "passwordstaff").param("password", "NewTest123!"))
            .andExpect(status().isOk());
    }
}
