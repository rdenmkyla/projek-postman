package com.rmn.kasir;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class FixedClockConfig {

    public static final Instant FIXED_INSTANT = Instant.parse("2026-12-28T07:05:00Z");
    public static final ZoneId ZONE = ZoneId.of("Asia/Jakarta");

    @Bean
    @Primary
    public Clock fixedClock() {
        return Clock.fixed(FIXED_INSTANT, ZONE);
    }
}
