package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
@Data
@Entity
@Table(name = "REMINDER_EMAIL_INTERVAL")

public class ReminderEmailInterval {

    @Id
    @Column(name = "PREFERENCE_NAME", length = 20)
    private String preferenceName;

    @Column(name = "VALUE")
    private Integer value;
}

