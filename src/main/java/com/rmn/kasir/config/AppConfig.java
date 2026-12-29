package com.rmn.kasir.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Pengaturan umum: zona waktu WIB dipakai untuk tanggal transaksi dan laporan.
@Configuration
public class AppConfig {

    public static final ZoneId ZONE = ZoneId.of("Asia/Jakarta");

    @Bean
    public Clock clock() {
        return Clock.system(ZONE);
    }
}
