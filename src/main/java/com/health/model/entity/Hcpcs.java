package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * Entity class representing the HCPCS table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HCPCS")
@Data // Generates getters, setters, equals, hashCode, and toString methods
public class Hcpcs extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "HCPCS_ID", length = 20, unique = true, nullable = false)
    private String hcpcsId; // Primary Key

    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription; // Short description of HCPCS

    @Column(name = "LONG_DESCRIPTION", length = 255)
    private String longDescription; // Long description of HCPCS

}
