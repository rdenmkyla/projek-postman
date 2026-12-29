package com.rmn.kasir.dto;

import jakarta.validation.constraints.NotBlank;

// Body untuk POST /api/auth/login.
public record AuthRequest(
        @NotBlank(message = "Username wajib diisi")
        String username,

        @NotBlank(message = "Password wajib diisi")
        String password) {
}
