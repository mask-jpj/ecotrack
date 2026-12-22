package com.ecotrack.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ecotrack")
public record EcoTrackProperties(
        int overflowThreshold,
        int overdueHours,
        int disposalAlertPercent,
        boolean seedData) {
}
