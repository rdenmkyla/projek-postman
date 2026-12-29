package com.rmn.kasir.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rmn.kasir.dto.AuthRequest;
import com.rmn.kasir.dto.AuthResponse;
import com.rmn.kasir.dto.MeResponse;
import com.rmn.kasir.service.AuthService;

import jakarta.validation.Valid;

// Endpoint autentikasi: login dan cek user yang sedang login.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return authService.login(request);
    }

    // GET /api/auth/me (butuh token)
    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {
        return authService.me(authentication.getName());
    }
}
