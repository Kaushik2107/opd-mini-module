package com.example.opd.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

// Accepts the fields needed to book a visit.
public record BookingRequest(@NotNull Long patientId, @NotBlank @Size(max = 100) String doctor,
                             @NotNull @FutureOrPresent LocalDateTime appointmentTime) {}
