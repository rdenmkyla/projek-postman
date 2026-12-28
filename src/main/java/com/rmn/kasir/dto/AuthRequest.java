package com.rmn.kasir.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @NotBlank(message = "Username wajib diisi")
        String username,

        @NotBlank(message = "Password wajib diisi")
        String password) {
}
