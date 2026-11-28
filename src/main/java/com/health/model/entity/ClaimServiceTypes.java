package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CLAIM_SERVICE_TYPES")
@Data
public class ClaimServiceTypes {
    
    @Id
    @Column(name = "CODE")
    private String code;
    
    @Column(name = "SERVICE_TYPES", nullable = false)
    private String serviceTypes;
}