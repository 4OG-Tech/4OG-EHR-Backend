package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * Entity class representing the HEALTH_CARE_PARTY_SMS_COUNTRY table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PARTY_SMS_COUNTRY")
@IdClass(HealthCarePartySmsCountryIdCK.class)
@EqualsAndHashCode(callSuper = true)
@Data
public class HealthCarePartySmsCountry extends Auditable implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
    @Column(name = "COUNTRY_CODE", length = 20, nullable = false)
    private String countryCode;

    @Id
    @Column(name = "SUBSCRIPTION_PLAN", length = 50, nullable = false)
    private String subscriptionPlan;

    @Column(name = "COUNTRY_NAME", length = 100)
    private String countryName;

    @Column(name = "SMS_LIMIT", length = 20)
    private String smsLimit;
}