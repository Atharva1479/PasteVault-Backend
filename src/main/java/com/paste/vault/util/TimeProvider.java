package com.paste.vault.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class TimeProvider {

    @Value("${app.test-mode:false}")
    private boolean testMode;

    /**
     * Returns current time.
     * In test mode, if testTimeMs is provided, uses that instead of system time.
     */
    public Instant getCurrentTime(Long testTimeMs) {
        if (testMode && testTimeMs != null) {
            return Instant.ofEpochMilli(testTimeMs);
        }
        return Instant.now();
    }

    /**
     * Returns current time using system clock
     */
    public Instant getCurrentTime() {
        return Instant.now();
    }

    /**
     * Calculates expiry time from now + ttlSeconds
     */
    public Instant calculateExpiryTime(Integer ttlSeconds, Long testTimeMs) {
        if (ttlSeconds == null) {
            return null;
        }
        Instant now = getCurrentTime(testTimeMs);
        return now.plusSeconds(ttlSeconds);
    }

    public boolean isTestMode() {
        return testMode;
    }
}