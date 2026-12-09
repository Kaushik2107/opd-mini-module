package com.example.opd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

// Accepts the new doctor and time for an existing booked visit.
public record RescheduleRequest(@NotNull @Positive Long doctorId,
                                @NotNull @FutureOrPresent LocalDateTime appointmentTime) {}
