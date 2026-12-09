package com.example.opd;

import com.example.opd.dto.BookingRequest;
import com.example.opd.entity.Patient;
import com.example.opd.repository.*;
import com.example.opd.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Verifies patient pages, appointment filters and live dashboard totals.
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:listingtest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "OPD_USERNAME=teststaff", "OPD_PASSWORD=TestPass123!"
})
@AutoConfigureMockMvc
@WithMockUser(username = "teststaff", roles = "STAFF")
class ListingFeaturesTest {
    @Autowired private MockMvc mvc;
    @Autowired private PatientRepository patients;
    @Autowired private DoctorRepository doctors;
    @Autowired private AppointmentRepository appointments;
    @Autowired private AppointmentService service;

    // Creates named sample records for isolated filter assertions.
    private Patient patient(String name) {
        Patient patient = new Patient();
        patient.setName(name); patient.setGender("Other"); patient.setAge(30); patient.setPhone("9000000000");
        return patients.save(patient);
    }
    // Returns the correct page sizes and totals for a filtered patient list.
    @Test
    void patientPaginationReturnsMatchingRecords() throws Exception {
        for (int i = 0; i < 12; i++) patient("Paged patient " + i);
        mvc.perform(get("/api/patients/page").param("search", "Paged patient").param("size", "5"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(12))
            .andExpect(jsonPath("$.totalPages").value(3)).andExpect(jsonPath("$.content.length()").value(5));
        mvc.perform(get("/api/patients/page").param("search", "Paged patient").param("size", "5").param("page", "2"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.page").value(2)).andExpect(jsonPath("$.content.length()").value(2));
    }
    // Combines doctor, patient and status filters and counts each visit once.
    @Test
    void appointmentFiltersAndDashboardAgree() throws Exception {
        Patient patient = patient("Filter sample");
        var doctor = doctors.findAll().get(0);
        var otherDoctor = doctors.findAll().get(1);
        LocalDate day = LocalDate.now().plusDays(20);
        var booked = service.book(new BookingRequest(patient.getId(), doctor.getId(), day.atTime(10, 0)));
        var completed = service.book(new BookingRequest(patient.getId(), doctor.getId(), day.atTime(10, 30)));
        completed.setStatus("COMPLETED"); appointments.save(completed);
        var cancelled = service.book(new BookingRequest(patient.getId(), otherDoctor.getId(), day.atTime(11, 0)));
        service.cancel(cancelled.getId());
        mvc.perform(get("/api/appointments/page").param("date", day.toString()).param("doctorId", doctor.getId().toString())
            .param("status", "BOOKED").param("search", "Filter sample"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].id").value(booked.getId()));
        mvc.perform(get("/api/appointments/page").param("date", day.toString()).param("size", "1").param("page", "1"))
            .andExpect(jsonPath("$.totalPages").value(3)).andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/dashboard").param("date", day.toString()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3)).andExpect(jsonPath("$.booked").value(1))
            .andExpect(jsonPath("$.completed").value(1)).andExpect(jsonPath("$.cancelled").value(1));
        service.cancel(booked.getId());
        mvc.perform(get("/api/dashboard").param("date", day.toString()))
            .andExpect(jsonPath("$.booked").value(0)).andExpect(jsonPath("$.cancelled").value(2));
        mvc.perform(get("/api/appointments/page").param("status", "INVALID")).andExpect(status().isBadRequest());
    }
}
