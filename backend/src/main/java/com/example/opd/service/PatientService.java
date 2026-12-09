package com.example.opd.service;
import com.example.opd.entity.Patient;
import com.example.opd.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import com.example.opd.dto.PageResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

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
    // Updates patient details without changing their appointment links.
    public Patient update(Long id, Patient input) {
        Patient patient = get(id);
        patient.setName(input.getName().trim());
        patient.setGender(input.getGender());
        patient.setAge(input.getAge());
        patient.setPhone(input.getPhone());
        return repository.save(patient);
    }
    // Lists patients matching the search text.
    public List<Patient> search(String search) {
        return repository.findByNameContainingIgnoreCaseOrPhoneContainingOrderByIdDesc(search.trim(), search.trim());
    }
    // Returns a bounded patient page in newest-first order.
    public PageResult<Patient> page(String search, int page, int size) {
        var pageable = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 50)), Sort.by("id").descending());
        return PageResult.from(repository.findByNameContainingIgnoreCaseOrPhoneContaining(search.trim(), search.trim(), pageable));
    }
    // Finds a patient or returns HTTP 404.
    public Patient get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }
}
