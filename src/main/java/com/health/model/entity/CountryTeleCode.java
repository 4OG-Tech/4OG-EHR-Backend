package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing a Country Telephone Code mapping in the system.
 * This entity extends Auditable to inherit auditing fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "COUNTRY_TELE_CODE")
public class CountryTeleCode extends Auditable {

    @Id
    @Column(name = "COUNTRY_CODE", length = 20, nullable = false)
    private String countryCode;
    
    @Column(name = "TELE_CODE", length = 60)
    private String teleCode;
    
}
