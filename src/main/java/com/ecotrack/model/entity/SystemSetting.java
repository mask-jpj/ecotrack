package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
public class SystemSetting {
    @Id @Column(length = 60)
    public String settingKey;
    @Column(nullable = false, length = 200)
    public String settingValue;

    public SystemSetting() {}

    public SystemSetting(String key, String value) {
        this.settingKey = key;
        this.settingValue = value;
    }
}
