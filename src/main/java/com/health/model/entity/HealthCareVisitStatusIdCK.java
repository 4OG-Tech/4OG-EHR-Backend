package com.health.model.entity;

import java.io.Serializable;
import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class HealthCareVisitStatusIdCK implements Serializable  {
	
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    @Column(name = "STATUS_ID", length = 20, nullable = false)
    private String statusId;

    @Column(name = "STATUS_DATE", nullable = false)
    private Timestamp statusDate;
}
