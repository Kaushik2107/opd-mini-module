package com.example.opd.service;

import com.example.opd.entity.Doctor;
import com.example.opd.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

// Supplies doctors for listing and appointment changes.
@Service
public class DoctorService {
    private final DoctorRepository repository;
    // Receives the doctor repository.
    public DoctorService(DoctorRepository repository) { this.repository = repository; }
    // Lists the available doctors.
    public List<Doctor> list() { return repository.findAllByOrderByNameAsc(); }
    // Locks a doctor inside the caller's transaction.
    public Doctor lock(Long id) {
        return repository.findForBooking(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }
}
