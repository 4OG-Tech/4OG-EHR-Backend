package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "MIGRATION")
@Data
@EqualsAndHashCode(callSuper = true)
public class Migration extends Auditable {

    /** Primary key for the migration table. */
    @Id
    @Column(name = "MIGRATE_ID", nullable = false, length = 20)
    private String migrateId;

    /** Description of the migration. */
    @Column(name = "DESCRIPTION", length = 1000)
    private String description;

    /** Name associated with the migration. */
    @Column(name = "NAME", length = 100)
    private String name;

    /** Email associated with the migration. */
    @Column(name = "EMAIL", length = 50)
    private String email;

    /** Patients involved in the migration. */
    @Column(name = "PATIENTS", length = 250)
    private String patients;

    /** Platform related to the migration. */
    @Column(name = "PLATFORM", length = 250)
    private String platform;

    /** Country code for the migration. */
    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode;

    /** Contact number for the migration. */
    @Column(name = "CONTACT_NUMBER", length = 50)
    private String contactNumber;

}
