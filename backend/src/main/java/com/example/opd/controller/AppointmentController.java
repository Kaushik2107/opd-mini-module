package com.example.opd.controller;
import com.example.opd.dto.*;
import com.example.opd.entity.Appointment;
import com.example.opd.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

// Exposes booking and consultation REST endpoints.
@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService service;
    // Receives the appointment service.
    public AppointmentController(AppointmentService service) { this.service = service; }
    // Creates an appointment.
    @PostMapping("/appointments") @ResponseStatus(HttpStatus.CREATED)
    public Appointment book(@Valid @RequestBody BookingRequest request) { return service.book(request); }
    // Changes the doctor or time of a booked appointment.
    @PutMapping("/appointments/{id}/reschedule")
    public Appointment reschedule(@PathVariable Long id, @Valid @RequestBody RescheduleRequest request) { return service.reschedule(id, request); }
    // Marks a booked appointment cancelled.
    @PutMapping("/appointments/{id}/cancel")
    public Appointment cancel(@PathVariable Long id) { return service.cancel(id); }
    // Lists today's visits unless a date is supplied.
    @GetMapping("/appointments")
    public List<Appointment> list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.list(date == null ? LocalDate.now() : date);
    }
    // Returns the filtered appointment table page.
    @GetMapping("/appointments/page")
    public PageResult<Appointment> page(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long doctorId, @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.page(date == null ? LocalDate.now() : date, doctorId, status, search, page, size);
    }
    // Returns the selected day's dashboard counts.
    @GetMapping("/dashboard")
    public Map<String, Long> dashboard(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.dashboard(date == null ? LocalDate.now() : date);
    }
    // Completes one consultation.
    @PutMapping("/appointments/{id}/consultation")
    public Appointment complete(@PathVariable Long id, @Valid @RequestBody ConsultationRequest request) { return service.complete(id, request); }
    // Lists a patient's completed consultations.
    @GetMapping("/patients/{id}/consultations")
    public List<Appointment> history(@PathVariable Long id) { return service.history(id); }
}
