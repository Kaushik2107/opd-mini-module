package com.example.opd.repository;
import com.example.opd.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Handles patient database access.
public interface PatientRepository extends JpaRepository<Patient, Long> {
    // Searches by part of a name or phone.
    List<Patient> findByNameContainingIgnoreCaseOrPhoneContainingOrderByIdDesc(String name, String phone);
}
