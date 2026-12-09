package com.example.opd.repository;
import com.example.opd.entity.Appointment;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// Handles appointment database access.
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    // Filters a day's appointments by patient, doctor and status.
    @Query("""
        select a from Appointment a where a.appointmentTime >= :start and a.appointmentTime < :end
        and (:doctorId is null or a.doctorDetails.id = :doctorId)
        and (:status = '' or a.status = :status)
        and (lower(a.patient.name) like lower(concat('%', :search, '%')) or a.patient.phone like concat('%', :search, '%'))
        """)
    Page<Appointment> searchPage(LocalDateTime start, LocalDateTime end, Long doctorId, String status, String search, Pageable pageable);
    // Counts a day's visits for one dashboard status card.
    long countByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanAndStatus(LocalDateTime start, LocalDateTime end, String status);
    // Finds old appointments needing a doctor link.
    List<Appointment> findByDoctorDetailsIsNull();
    // Checks the same minute, excluding a rescheduled row and cancelled visits.
    boolean existsByDoctorDetailsIdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanAndStatusNotAndIdNot(
        Long doctorId, LocalDateTime start, LocalDateTime end, String status, Long excludedId);
    // Locks a visit so cancellation and completion cannot overwrite each other.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.id = :id")
    Optional<Appointment> findForChange(Long id);
    // Finds appointments within a day's boundaries.
    List<Appointment> findByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(LocalDateTime start, LocalDateTime end);
    // Finds completed visits for one patient.
    List<Appointment> findByPatientIdAndStatusOrderByAppointmentTimeDesc(Long patientId, String status);
}
