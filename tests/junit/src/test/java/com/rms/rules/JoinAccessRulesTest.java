package com.rms.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static com.rms.rules.JoinAccessRules.ttlSeconds;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lab 2 Function6 — Interview join access")
class JoinAccessRulesTest {
    private static final Instant START = Instant.parse("2026-06-01T10:00:00Z");
    private static final Instant END = START.plusSeconds(1800);
    private static final Instant CLOSE = END.plusSeconds(1800);

    private static long join(Instant now) {
        return ttlSeconds("CONFIRMED", START, END, now, true, true, true);
    }

    @Test @DisplayName("UTCID01 — valid window returns a maximum TTL of 300 seconds")
    void normal() {
        assertEquals(300, join(START));
    }

    @Test @DisplayName("UTCID02 — reject PROPOSED, CANCELLED and COMPLETED")
    void unconfirmed() {
        for (String status : List.of("PROPOSED", "CANCELLED", "COMPLETED")) {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> ttlSeconds(status, START, END, START, true, true, true));
            assertEquals("STATE_CONFLICT", error.getMessage());
        }
    }

    @Test @DisplayName("UTCID03 — one second before opening")
    void early() {
        assertEquals("TIME_CONFLICT", assertThrows(IllegalArgumentException.class,
                () -> join(START.minusSeconds(601))).getMessage());
    }

    @Test @DisplayName("UTCID04 — exact end plus thirty minutes is excluded")
    void closed() {
        assertEquals("TIME_CONFLICT", assertThrows(IllegalArgumentException.class, () -> join(CLOSE)).getMessage());
    }

    @Test @DisplayName("UTCID05 — outsider is denied")
    void outsider() {
        assertEquals("ACTION_FORBIDDEN", assertThrows(IllegalArgumentException.class,
                () -> ttlSeconds("CONFIRMED", START, END, START, false, true, true)).getMessage());
    }

    @Test @DisplayName("UTCID06 — locked account is denied")
    void locked() {
        assertEquals("ACTION_FORBIDDEN", assertThrows(IllegalArgumentException.class,
                () -> ttlSeconds("CONFIRMED", START, END, START, true, false, true)).getMessage());
    }

    @Test @DisplayName("UTCID07 — suspended company is denied")
    void suspended() {
        assertEquals("ACTION_FORBIDDEN", assertThrows(IllegalArgumentException.class,
                () -> ttlSeconds("CONFIRMED", START, END, START, true, true, false)).getMessage());
    }

    @Test @DisplayName("UTCID08 — exact start minus ten minutes is included")
    void opensNow() {
        assertEquals(300, join(START.minusSeconds(600)));
    }

    @Test @DisplayName("UTCID09 — two minutes remain before closing")
    void boundedTtl() {
        assertEquals(120, join(CLOSE.minusSeconds(120)));
    }

    @Test @DisplayName("UTCID10 — bounded TTL and sub-second regression CR-DEF-05")
    void finalSecond() {
        assertEquals(120, join(CLOSE.minusSeconds(120)));
        assertEquals(1, join(CLOSE.minusSeconds(1)));
        assertEquals("TIME_CONFLICT", assertThrows(IllegalArgumentException.class,
                () -> join(CLOSE.minusMillis(999))).getMessage());
    }
}
