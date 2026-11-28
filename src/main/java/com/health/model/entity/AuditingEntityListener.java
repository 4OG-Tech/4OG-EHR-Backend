package com.health.model.entity;

import com.health.util.Utils;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDateTime;

public class AuditingEntityListener {

    @PrePersist
    public void setCreatedTimestamps(Auditable entity) {
        LocalDateTime now = Utils.getCurrentTimeInUserZone();
        entity.setCreatedStamp(now);
        entity.setCreatedTxStamp(now);
        entity.setLastUpdatedStamp(now);
        entity.setLastUpdatedTxStamp(now);
    }

    @PreUpdate
    public void setUpdatedTimestamps(Auditable entity) {
        LocalDateTime now = Utils.getCurrentTimeInUserZone();
        entity.setLastUpdatedStamp(now);
        entity.setLastUpdatedTxStamp(now);
    }
}
