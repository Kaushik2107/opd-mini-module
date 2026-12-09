package com.example.opd;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.opd.repository.DoctorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Checks the complete REST flow with a real temporary database.
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:opdtest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "OPD_USERNAME=teststaff", "OPD_PASSWORD=TestPass123!"
})
@AutoConfigureMockMvc
@WithMockUser(username = "teststaff", roles = "STAFF")
class OpdFlowTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private DoctorRepository doctors;

    // Registers, searches, books, completes and checks patient history.
    @Test
    void patientToConsultationFlow() throws Exception {
        String patient = mvc.perform(post("/api/patients").with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Demo Patient\",\"gender\":\"Female\",\"age\":28,\"phone\":\"9876543210\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long patientId = json.readTree(patient).get("id").asLong();
        mvc.perform(get("/api/patients").param("search", "demo"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(patientId));
        mvc.perform(get("/api/patients").param("search", "987654"))
            .andExpect(jsonPath("$[0].id").value(patientId));
        String booking = json.writeValueAsString(Map.of("patientId", patientId, "doctorId", doctors.findAll().get(0).getId(),
            "appointmentTime", LocalDateTime.now().plusMinutes(10).toString()));
        String appointment = mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(booking))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("BOOKED"))
            .andReturn().getResponse().getContentAsString();
        long id = json.readTree(appointment).get("id").asLong();
        mvc.perform(get("/api/appointments").param("date", LocalDateTime.now().plusMinutes(10).toLocalDate().toString()))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        String consultation = "{\"temperature\":36.8,\"pulse\":72,\"notes\":\"Rest and drink water\"}";
        mvc.perform(put("/api/appointments/{id}/consultation", id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(consultation))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("COMPLETED"));
        mvc.perform(get("/api/patients/{id}/consultations", patientId))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].notes").value("Rest and drink water"));
        mvc.perform(put("/api/appointments/{id}/consultation", id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(consultation))
            .andExpect(status().isConflict());
    }

    // Rejects invalid patient data and unknown patient references.
    @Test
    void invalidRequestsAreRejected() throws Exception {
        mvc.perform(post("/api/patients").with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"\",\"gender\":\"Male\",\"age\":-1,\"phone\":\"abc\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get("/api/patients/999999/consultations")).andExpect(status().isNotFound());
        String booking = json.writeValueAsString(Map.of("patientId", 999999, "doctorId", doctors.findAll().get(0).getId(),
            "appointmentTime", LocalDateTime.now().plusDays(1).toString()));
        mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(booking))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/appointments").param("date", "wrong"))
            .andExpect(status().isBadRequest());
    }
}
