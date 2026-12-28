package com.rmn.kasir;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

class AuthIntegrationTest extends IntegrationTestSupport {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Test
    void loginBerhasilMengembalikanToken() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(blankOrNullString())));
    }

    @Test
    void loginPasswordSalahMengembalikan401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"999\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Username atau password salah"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"));
    }

    @Test
    void loginTanpaPasswordMengembalikan400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Password wajib diisi"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"));
    }

    @Test
    void meDenganTokenMengembalikanAdmin() throws Exception {
        String token = login();

        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void meTanpaTokenMengembalikan401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Belum login atau token tidak ada"))
                .andExpect(jsonPath("$.path").value("/api/auth/me"));
    }

    @Test
    void endpointProdukTanpaTokenMengembalikan401() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Belum login atau token tidak ada"))
                .andExpect(jsonPath("$.path").value("/api/products"));
    }

    @Test
    void endpointPenjualanDenganTokenNgawurMengembalikan401() throws Exception {
        mockMvc.perform(get("/api/sales").header(HttpHeaders.AUTHORIZATION, "Bearer abc123"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Token tidak valid atau kedaluwarsa"))
                .andExpect(jsonPath("$.path").value("/api/sales"));
    }

    @Test
    void tokenKedaluwarsaMengembalikan401() throws Exception {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        long past = System.currentTimeMillis() - 7_200_000L;
        String expiredToken = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date(past))
                .expiration(new Date(past + 3_600_000L))
                .signWith(key)
                .compact();

        mockMvc.perform(get("/api/products").header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Token tidak valid atau kedaluwarsa"));
    }
}
