package com.example.opd.controller;
import com.example.opd.entity.Patient;
import com.example.opd.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import com.example.opd.dto.PageResult;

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
    // Updates the selected patient's registration details.
    @PutMapping("/{id}")
    public Patient update(@PathVariable Long id, @Valid @RequestBody Patient patient) { return service.update(id, patient); }
    // Lists or searches patients.
    @GetMapping
    public List<Patient> list(@RequestParam(defaultValue = "") String search) { return service.search(search); }
    // Lists a page for the patient table while retaining the full dropdown endpoint.
    @GetMapping("/page")
    public PageResult<Patient> page(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return service.page(search, page, size);
    }
}
