package com.example.opd.controller;

import com.example.opd.entity.Doctor;
import com.example.opd.service.DoctorService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// Exposes the doctor dropdown data.
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService service;
    // Receives the doctor service.
    public DoctorController(DoctorService service) { this.service = service; }
    // Returns doctors in name order.
    @GetMapping
    public List<Doctor> list() { return service.list(); }
}
