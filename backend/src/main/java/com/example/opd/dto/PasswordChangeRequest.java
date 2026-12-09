package com.example.opd.dto;

import jakarta.validation.constraints.*;

// Accepts the current password and the replacement password.
public record PasswordChangeRequest(@NotBlank @Size(max = 72) String currentPassword,
                                    @NotBlank @Size(min = 8, max = 72) String newPassword) {}
