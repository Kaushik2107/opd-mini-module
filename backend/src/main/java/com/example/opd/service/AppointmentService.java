package com.example.opd.service;
import com.example.opd.dto.*;
import com.example.opd.entity.Appointment;
import com.example.opd.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDate;
import java.util.List;

// Contains booking and consultation operations.
@Service
public class AppointmentService {
    private final AppointmentRepository repository;
    private final PatientService patients;
    // Receives the required database services.
    public AppointmentService(AppointmentRepository repository, PatientService patients) {
        this.repository = repository;
        this.patients = patients;
    }
    // Books a visit for an existing patient.
    public Appointment book(BookingRequest request) {
        Appointment appointment = new Appointment();
        appointment.setPatient(patients.get(request.patientId()));
        appointment.setDoctor(request.doctor().trim());
        appointment.setAppointmentTime(request.appointmentTime());
        return repository.save(appointment);
    }
    // Lists appointments for the selected day.
    public List<Appointment> list(LocalDate date) {
        return repository.findByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
    // Saves vitals and marks the visit complete.
    @Transactional
    public Appointment complete(Long id, ConsultationRequest request) {
        Appointment appointment = repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if ("COMPLETED".equals(appointment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Consultation is already complete");
        }
        if (appointment.getAppointmentTime().toLocalDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A future appointment cannot be completed");
        }
        appointment.setTemperature(request.temperature());
        appointment.setPulse(request.pulse());
        appointment.setNotes(request.notes().trim());
        appointment.setStatus("COMPLETED");
        return repository.save(appointment);
    }
    // Returns completed consultations for a patient.
    public List<Appointment> history(Long patientId) {
        patients.get(patientId);
        return repository.findByPatientIdAndStatusOrderByAppointmentTimeDesc(patientId, "COMPLETED");
    }
}
