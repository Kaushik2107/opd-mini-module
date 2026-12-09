package com.example.opd.repository;
import com.example.opd.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

// Handles appointment database access.
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    // Finds appointments within a day's boundaries.
    List<Appointment> findByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(LocalDateTime start, LocalDateTime end);
    // Finds completed visits for one patient.
    List<Appointment> findByPatientIdAndStatusOrderByAppointmentTimeDesc(Long patientId, String status);
}
