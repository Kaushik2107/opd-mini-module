package com.example.opd.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

// Accepts the fields needed to book a visit.
public record BookingRequest(@NotNull @Positive Long patientId, @NotNull @Positive Long doctorId,
                             @NotNull @FutureOrPresent LocalDateTime appointmentTime) {}
