package com.example.opd.config;

import com.example.opd.entity.Doctor;
import com.example.opd.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Seeds doctors and links appointments saved before the dropdown was added.
@Component
public class DoctorInitializer implements CommandLineRunner {
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    // Receives both repositories for the one-time data upgrade.
    public DoctorInitializer(DoctorRepository doctors, AppointmentRepository appointments) {
        this.doctors = doctors;
        this.appointments = appointments;
    }
    // Preserves existing appointments and adds missing doctor links.
    @Override
    @Transactional
    public void run(String... args) {
        if (doctors.count() == 0) {
            for (String name : new String[]{"Dr. Sharma", "Dr. Mehta", "Dr. Patel"}) {
                Doctor doctor = new Doctor();
                doctor.setName(name);
                doctors.save(doctor);
            }
        }
        for (var appointment : appointments.findByDoctorDetailsIsNull()) {
            String name = appointment.getDoctor().trim();
            Doctor doctor = doctors.findAll().stream()
                .filter(d -> d.getName().replace(" ", "").equalsIgnoreCase(name.replace(" ", "")))
                .findFirst().orElseGet(() -> {
                    Doctor added = new Doctor();
                    added.setName(name);
                    return doctors.save(added);
                });
            appointment.setDoctorDetails(doctor);
            appointments.save(appointment);
        }
    }
}
