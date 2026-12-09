package com.example.opd;

import com.example.opd.dto.BookingRequest;
import com.example.opd.entity.Patient;
import com.example.opd.entity.Appointment;
import com.example.opd.config.DoctorInitializer;
import com.example.opd.repository.*;
import com.example.opd.service.AppointmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Checks patient editing, visit changes and collision protection.
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:workflowtest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "OPD_USERNAME=teststaff", "OPD_PASSWORD=TestPass123!"
})
@AutoConfigureMockMvc
@WithMockUser(username = "teststaff", roles = "STAFF")
class WorkflowUpdateTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private DoctorRepository doctors;
    @Autowired private PatientRepository patients;
    @Autowired private AppointmentRepository appointments;
    @Autowired private AppointmentService service;
    @Autowired private DoctorInitializer initializer;

    // Creates a sample patient for one test.
    private Long patient() {
        Patient patient = new Patient();
        patient.setName("Workflow sample"); patient.setGender("Other"); patient.setAge(30); patient.setPhone("9000000000");
        return patients.save(patient).getId();
    }
    // Books a visit through the API and returns its ID.
    private Long book(Long patient, Long doctor, LocalDateTime time) throws Exception {
        String body = json.writeValueAsString(Map.of("patientId", patient, "doctorId", doctor, "appointmentTime", time.toString()));
        var result = mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
    // Saves a patient correction and checks existing appointment links.
    @Test
    void patientEditPreservesAppointments() throws Exception {
        Long patient = patient();
        Long visit = book(patient, doctors.findAll().get(0).getId(), LocalDateTime.now().plusDays(2));
        mvc.perform(put("/api/patients/{id}", patient).with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Corrected name\",\"gender\":\"Female\",\"age\":31,\"phone\":\"9000000002\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(patient));
        assertEquals("Corrected name", appointments.findById(visit).orElseThrow().getPatient().getName());
        mvc.perform(put("/api/patients/999999").with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Missing\",\"gender\":\"Other\",\"age\":31,\"phone\":\"9000000002\"}"))
            .andExpect(status().isNotFound());
    }
    // Blocks an occupied minute, but cancellation frees it for another booking.
    @Test
    void duplicateBookingAndCancelledVisitsAreHandled() throws Exception {
        Long patient = patient();
        var doctor = doctors.findAll().get(0).getId();
        var time = LocalDateTime.now().plusDays(3).withSecond(0).withNano(0);
        Long visit = book(patient, doctor, time);
        String input = json.writeValueAsString(Map.of("patientId", patient, "doctorId", doctor, "appointmentTime", time.plusSeconds(20).toString()));
        mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(input))
            .andExpect(status().isConflict());
        book(patient, doctors.findAll().get(1).getId(), time);
        mvc.perform(put("/api/appointments/{id}/cancel", visit).with(csrf()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        book(patient, doctor, time);
        mvc.perform(put("/api/appointments/{id}/cancel", visit).with(csrf())).andExpect(status().isConflict());
        mvc.perform(put("/api/appointments/{id}/consultation", visit).with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("{\"temperature\":36.8,\"pulse\":72,\"notes\":\"Should be rejected\"}"))
            .andExpect(status().isConflict());
    }
    // Rejects a conflicting reschedule without changing the original visit.
    @Test
    void reschedulingChecksSlotsAndStatuses() throws Exception {
        Long patient = patient();
        Long doctor = doctors.findAll().get(0).getId();
        var time = LocalDateTime.now().plusDays(4).withSecond(0).withNano(0);
        Long first = book(patient, doctor, time);
        Long second = book(patient, doctor, time.plusMinutes(30));
        String clash = json.writeValueAsString(Map.of("doctorId", doctor, "appointmentTime", time.toString()));
        mvc.perform(put("/api/appointments/{id}/reschedule", second).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(clash))
            .andExpect(status().isConflict());
        assertEquals(time.plusMinutes(30), appointments.findById(second).orElseThrow().getAppointmentTime());
        String moved = json.writeValueAsString(Map.of("doctorId", doctor, "appointmentTime", time.plusDays(1).toString()));
        mvc.perform(put("/api/appointments/{id}/reschedule", second).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(moved))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("BOOKED"));
        mvc.perform(put("/api/appointments/{id}/reschedule", first).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(clash))
            .andExpect(status().isOk());
        mvc.perform(put("/api/appointments/{id}/cancel", second).with(csrf())).andExpect(status().isOk());
        mvc.perform(put("/api/appointments/{id}/reschedule", second).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(moved))
            .andExpect(status().isConflict());
    }
    // Supplies field-level errors and rejects missing doctors and past dates.
    @Test
    void fieldValidationAndDoctorLookupWork() throws Exception {
        mvc.perform(get("/api/doctors")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").exists());
        mvc.perform(post("/api/patients").with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"\",\"gender\":\"Other\",\"age\":-1,\"phone\":\"bad\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.age").exists()).andExpect(jsonPath("$.errors.phone").exists());
        String input = json.writeValueAsString(Map.of("patientId", patient(), "doctorId", 999999,
            "appointmentTime", LocalDateTime.now().plusDays(7).toString()));
        mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(input))
            .andExpect(status().isNotFound());
        String past = json.writeValueAsString(Map.of("patientId", patient(), "doctorId", doctors.findAll().get(0).getId(),
            "appointmentTime", LocalDateTime.now().minusDays(1).toString()));
        mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(past))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.appointmentTime").exists());
    }
    // Upgrades an old text-only doctor without losing its consultation.
    @Test
    void existingAppointmentsKeepTheirDetailsDuringUpgrade() throws Exception {
        Appointment old = new Appointment();
        old.setPatient(patients.findById(patient()).orElseThrow());
        old.setDoctor("Dr.sharma"); old.setAppointmentTime(LocalDateTime.now().minusDays(2));
        old.setStatus("COMPLETED"); old.setTemperature(36.8); old.setPulse(72); old.setNotes("Existing notes");
        Long id = appointments.save(old).getId();
        initializer.run();
        Appointment upgraded = appointments.findById(id).orElseThrow();
        assertNotNull(upgraded.getDoctorId());
        assertEquals("Dr. Sharma", upgraded.getDoctor());
        assertEquals("Existing notes", upgraded.getNotes());
        assertEquals("COMPLETED", upgraded.getStatus());
        mvc.perform(put("/api/appointments/{id}/cancel", id).with(csrf())).andExpect(status().isConflict());
        String change = json.writeValueAsString(Map.of("doctorId", upgraded.getDoctorId(), "appointmentTime", LocalDateTime.now().plusDays(8).toString()));
        mvc.perform(put("/api/appointments/{id}/reschedule", id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(change))
            .andExpect(status().isConflict());
    }
    // Proves two simultaneous requests cannot reserve the same doctor/minute.
    @Test
    void concurrentBookingsAllowOnlyOneReservation() throws Exception {
        Long patient = patient();
        var request = new BookingRequest(patient, doctors.findAll().get(0).getId(), LocalDateTime.now().plusDays(10));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Integer> book = () -> {
            start.await();
            try { service.book(request); return 201; }
            catch (ResponseStatusException exception) { return exception.getStatusCode().value(); }
        };
        try {
            Future<Integer> first = pool.submit(book);
            Future<Integer> second = pool.submit(book);
            start.countDown();
            List<Integer> results = new ArrayList<>(List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)));
            Collections.sort(results);
            assertEquals(List.of(201, 409), results);
        } finally { pool.shutdownNow(); }
    }
}
