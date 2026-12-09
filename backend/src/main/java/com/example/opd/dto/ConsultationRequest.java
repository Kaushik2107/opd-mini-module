package com.example.opd.dto;
import jakarta.validation.constraints.*;

// Accepts two vitals and the doctor's notes.
public record ConsultationRequest(@NotNull @DecimalMin("30.0") @DecimalMax("45.0") Double temperature,
                                  @NotNull @Min(20) @Max(250) Integer pulse,
                                  @NotBlank @Size(max = 2000) String notes) {}
