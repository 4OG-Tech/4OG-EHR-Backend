package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

/**
 * Entity class representing the status of a health care visit in the system.
 * This entity maintains a record of visit status changes over time.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_VISIT_STATUS")
public class HealthCareVisitStatus extends Auditable implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
    @EmbeddedId
    private  HealthCareVisitStatusIdCK id;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private transient HealthCareVisit healthCareVisit;

    @ManyToOne
    @JoinColumn(name = "STATUS_ID", referencedColumnName = "STATUS_ID", insertable = false, updatable = false)
    private StatusItem statusItem;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;
}