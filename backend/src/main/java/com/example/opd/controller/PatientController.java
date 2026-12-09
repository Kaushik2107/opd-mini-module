package com.example.opd.controller;
import com.example.opd.entity.Patient;
import com.example.opd.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

// Exposes patient REST endpoints.
@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientService service;
    // Receives the patient service.
    public PatientController(PatientService service) { this.service = service; }
    // Adds a patient after validation.
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Patient create(@Valid @RequestBody Patient patient) { return service.create(patient); }
    // Lists or searches patients.
    @GetMapping
    public List<Patient> list(@RequestParam(defaultValue = "") String search) { return service.search(search); }
}
