package com.rmn.kasir.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rmn.kasir.config.JwtUtil;
import com.rmn.kasir.dto.AuthRequest;
import com.rmn.kasir.dto.AuthResponse;
import com.rmn.kasir.dto.MeResponse;
import com.rmn.kasir.exception.ApiException;
import com.rmn.kasir.model.AppUser;
import com.rmn.kasir.repository.UserRepository;

// Logika login: cocokkan password dengan hash di database, lalu buat token JWT.
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest request) {
        AppUser user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(this::invalidCredentials);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }

        return new AuthResponse(jwtUtil.generateToken(user.getUsername()));
    }

    @Transactional(readOnly = true)
    public MeResponse me(String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Belum login atau token tidak ada"));
        return new MeResponse(user.getUsername(), user.getRole());
    }

    private ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Username atau password salah");
    }
}
