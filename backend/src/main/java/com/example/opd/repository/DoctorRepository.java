package com.example.opd.repository;

import com.example.opd.entity.Doctor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;

// Handles doctor records and booking locks.
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    // Lists doctors alphabetically.
    List<Doctor> findAllByOrderByNameAsc();
    // Locks one doctor until the booking transaction finishes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Doctor d where d.id = :id")
    Optional<Doctor> findForBooking(Long id);
}
