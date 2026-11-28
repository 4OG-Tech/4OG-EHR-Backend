package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Represents the PlanLimits entity, which maps to the "PLAN_LIMITS" table.
 * This entity stores the plan name, plan limit, and unlimited status.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PLAN_LIMITS")
@EqualsAndHashCode(callSuper = true)
public class PlanLimits extends Auditable {

    /**
     * Primary key for the PLAN_LIMITS table.
     * Represents the name of the plan.
     */
    @Id
    @Column(name = "PLAN_NAME", nullable = false, length = 50)
    private String planName;

    /**
     * Limit associated with the plan.
     */
    @Column(name = "PLAN_LIMIT")
    private Integer planLimit;

    /**
     * Indicates whether the plan has unlimited usage.
     */
    @Column(name = "IS_UNLIMITED", nullable = false)
    private Boolean isUnlimited = false;
}
