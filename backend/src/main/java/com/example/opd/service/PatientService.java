package com.example.opd.service;
import com.example.opd.entity.Patient;
import com.example.opd.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

// Contains patient operations.
@Service
public class PatientService {
    private final PatientRepository repository;
    // Receives the patient repository.
    public PatientService(PatientRepository repository) { this.repository = repository; }
    // Registers a new patient.
    public Patient create(Patient patient) {
        patient.setId(null);
        patient.setName(patient.getName().trim());
        return repository.save(patient);
    }
    // Lists patients matching the search text.
    public List<Patient> search(String search) {
        return repository.findByNameContainingIgnoreCaseOrPhoneContainingOrderByIdDesc(search.trim(), search.trim());
    }
    // Finds a patient or returns HTTP 404.
    public Patient get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }
}
