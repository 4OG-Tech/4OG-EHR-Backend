package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@RequiredArgsConstructor
@Table(name = "SPECIALTY")
public class Specialty extends Auditable{

    @Id
    @Column(name = "SPECIALTY_ID", length = 20, nullable = false)
    private String specialtyId;

    @Column(name = "SPECIALTY_TYPE_ID", length = 20, nullable = false)
    private String specialtyTypeId;

    @Column(name = "SPECIALTY_NAME", length = 255)
    private String specialtyName;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

}
