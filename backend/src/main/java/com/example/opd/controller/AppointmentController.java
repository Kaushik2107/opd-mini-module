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
    // Lists today's visits unless a date is supplied.
    @GetMapping("/appointments")
    public List<Appointment> list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.list(date == null ? LocalDate.now() : date);
    }
    // Completes one consultation.
    @PutMapping("/appointments/{id}/consultation")
    public Appointment complete(@PathVariable Long id, @Valid @RequestBody ConsultationRequest request) { return service.complete(id, request); }
    // Lists a patient's completed consultations.
    @GetMapping("/patients/{id}/consultations")
    public List<Appointment> history(@PathVariable Long id) { return service.history(id); }
}
