package com.example.opd.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

// Stores one appointment in the database.
@Entity
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "patient_id")
    private Patient patient;
    @NotBlank @Size(max = 100)
    private String doctor;
    @ManyToOne @JoinColumn(name = "doctor_id") @JsonIgnore
    private Doctor doctorDetails;
    @NotNull
    private LocalDateTime appointmentTime;
    
    private String status = "BOOKED";
    
    private Double temperature;
    
    private Integer pulse;
    @Column(length = 2000)
    private String notes;

    // Returns id.
    public Long getId() { return id; }
    // Sets id.
    public void setId(Long id) { this.id = id; }

    // Returns patient.
    public Patient getPatient() { return patient; }
    // Sets patient.
    public void setPatient(Patient patient) { this.patient = patient; }

    // Returns doctor.
    public String getDoctor() { return doctor; }
    // Sets doctor.
    public void setDoctor(String doctor) { this.doctor = doctor; }

    // Returns the linked doctor for internal database operations.
    public Doctor getDoctorDetails() { return doctorDetails; }
    // Links a doctor and keeps the existing display name field.
    public void setDoctorDetails(Doctor doctor) {
        this.doctorDetails = doctor;
        this.doctor = doctor.getName();
    }
    // Returns the doctor ID used by the frontend dropdown.
    public Long getDoctorId() { return doctorDetails == null ? null : doctorDetails.getId(); }

    // Returns appointmentTime.
    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    // Sets appointmentTime.
    public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }

    // Returns status.
    public String getStatus() { return status; }
    // Sets status.
    public void setStatus(String status) { this.status = status; }

    // Returns temperature.
    public Double getTemperature() { return temperature; }
    // Sets temperature.
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    // Returns pulse.
    public Integer getPulse() { return pulse; }
    // Sets pulse.
    public void setPulse(Integer pulse) { this.pulse = pulse; }

    // Returns notes.
    public String getNotes() { return notes; }
    // Sets notes.
    public void setNotes(String notes) { this.notes = notes; }
}
