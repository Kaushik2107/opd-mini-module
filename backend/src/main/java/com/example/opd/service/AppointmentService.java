package com.example.opd.service;
import com.example.opd.dto.*;
import com.example.opd.entity.Appointment;
import com.example.opd.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

// Contains booking and consultation operations.
@Service
public class AppointmentService {
    private final AppointmentRepository repository;
    private final PatientService patients;
    private final DoctorService doctors;
    // Receives the required database services.
    public AppointmentService(AppointmentRepository repository, PatientService patients, DoctorService doctors) {
        this.repository = repository;
        this.patients = patients;
        this.doctors = doctors;
    }
    // Books a visit for an existing patient.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Appointment book(BookingRequest request) {
        Appointment appointment = new Appointment();
        appointment.setPatient(patients.get(request.patientId()));
        appointment.setDoctorDetails(doctors.lock(request.doctorId()));
        LocalDateTime time = request.appointmentTime().withSecond(0).withNano(0);
        checkSlot(request.doctorId(), time, 0L);
        appointment.setAppointmentTime(time);
        return repository.save(appointment);
    }
    // Moves a booked visit to a free doctor/time slot.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Appointment reschedule(Long id, RescheduleRequest request) {
        Appointment appointment = getForChange(id);
        requireBooked(appointment);
        var doctor = doctors.lock(request.doctorId());
        LocalDateTime time = request.appointmentTime().withSecond(0).withNano(0);
        checkSlot(request.doctorId(), time, id);
        appointment.setDoctorDetails(doctor);
        appointment.setAppointmentTime(time);
        return repository.save(appointment);
    }
    // Cancels a booked visit and frees its doctor/time slot.
    @Transactional
    public Appointment cancel(Long id) {
        Appointment appointment = getForChange(id);
        requireBooked(appointment);
        appointment.setStatus("CANCELLED");
        return repository.save(appointment);
    }
    // Finds and locks an appointment or returns HTTP 404.
    private Appointment getForChange(Long id) {
        return repository.findForChange(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }
    // Stops completed or cancelled visits from being changed again.
    private void requireBooked(Appointment appointment) {
        if (!"BOOKED".equals(appointment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only booked appointments can be changed or completed");
        }
    }
    // Rejects an occupied minute while holding the doctor's booking lock.
    private void checkSlot(Long doctorId, LocalDateTime time, Long excludedId) {
        if (time.isBefore(LocalDateTime.now().withSecond(0).withNano(0))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a future appointment time");
        }
        if (repository.existsByDoctorDetailsIdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanAndStatusNotAndIdNot(
                doctorId, time, time.plusMinutes(1), "CANCELLED", excludedId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This doctor already has an appointment at that time. Choose another time or doctor.");
        }
    }
    // Lists appointments for the selected day.
    public List<Appointment> list(LocalDate date) {
        return repository.findByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
    // Searches a page of appointments for one day.
    public PageResult<Appointment> page(LocalDate date, Long doctorId, String status, String search, int page, int size) {
        if (!List.of("", "BOOKED", "COMPLETED", "CANCELLED").contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid appointment status");
        }
        var pageable = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 50)), Sort.by("appointmentTime").ascending().and(Sort.by("id")));
        return PageResult.from(repository.searchPage(date.atStartOfDay(), date.plusDays(1).atStartOfDay(), doctorId, status, search.trim(), pageable));
    }
    // Returns booked, completed and cancelled totals for the dashboard.
    public Map<String, Long> dashboard(LocalDate date) {
        var start = date.atStartOfDay();
        var end = date.plusDays(1).atStartOfDay();
        long booked = repository.countByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanAndStatus(start, end, "BOOKED");
        long completed = repository.countByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanAndStatus(start, end, "COMPLETED");
        long cancelled = repository.countByAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanAndStatus(start, end, "CANCELLED");
        return Map.of("total", booked + completed + cancelled, "booked", booked, "completed", completed, "cancelled", cancelled);
    }
    // Saves vitals and marks the visit complete.
    @Transactional
    public Appointment complete(Long id, ConsultationRequest request) {
        Appointment appointment = getForChange(id);
        requireBooked(appointment);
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
