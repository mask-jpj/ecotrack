package com.ecotrack.service;

import com.ecotrack.config.EcoTrackProperties;
import com.ecotrack.model.entity.SystemSetting;
import com.ecotrack.repository.SettingRepository;
import com.ecotrack.util.Check;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Runtime-editable settings (database) with environment-based defaults (EcoTrackProperties). */
@Service
public class SettingsService {
    public static final String OVERFLOW = "overflowThreshold";
    public static final String OVERDUE = "overdueHours";
    public static final String DISPOSAL = "disposalAlertPercent";

    private final SettingRepository repo;
    private final EcoTrackProperties props;

    public SettingsService(SettingRepository repo, EcoTrackProperties props) {
        this.repo = repo;
        this.props = props;
    }

    public int overflowThreshold() { return get(OVERFLOW, props.overflowThreshold()); }
    public int overdueHours() { return get(OVERDUE, props.overdueHours()); }
    public int disposalAlertPercent() { return get(DISPOSAL, props.disposalAlertPercent()); }

    private int get(String key, int fallback) {
        return repo.findById(key).map(s -> {
            try {
                return Integer.parseInt(s.settingValue.trim());
            } catch (NumberFormatException e) {
                return fallback;
            }
        }).orElse(fallback);
    }

    @Transactional
    public void update(int overflow, int overdueHours, int disposalPercent) {
        Check.that(overflow >= 1 && overflow <= 100, "Overflow threshold must be 1-100");
        Check.that(overdueHours >= 1 && overdueHours <= 720, "Overdue hours must be 1-720");
        Check.that(disposalPercent >= 1 && disposalPercent <= 100, "Disposal alert threshold must be 1-100");
        repo.save(new SystemSetting(OVERFLOW, String.valueOf(overflow)));
        repo.save(new SystemSetting(OVERDUE, String.valueOf(overdueHours)));
        repo.save(new SystemSetting(DISPOSAL, String.valueOf(disposalPercent)));
    }
}
