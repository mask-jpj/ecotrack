package com.ecotrack;

import com.ecotrack.config.EcoTrackProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EcoTrackApplicationTests {
    @Autowired EcoTrackProperties props;
    @Autowired PasswordEncoder encoder;

    @Test
    void contextLoadsWithConfiguredDefaults() {
        assertEquals(80, props.overflowThreshold());
        assertEquals(48, props.overdueHours());
        assertEquals(90, props.disposalAlertPercent());
    }

    @Test
    void passwordsAreHashedWithBcrypt() {
        String hash = encoder.encode("secret123");
        assertTrue(hash.startsWith("$2"));
        assertTrue(encoder.matches("secret123", hash));
    }
}
