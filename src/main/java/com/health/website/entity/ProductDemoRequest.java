package com.health.website.entity;

import com.health.model.entity.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
@Entity
@Data
@Table(name = "PRODUCT_DEMO_REQUEST")
public class ProductDemoRequest extends Auditable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DEMO_REQUEST_ID")
    private Integer demoRequestId;   // AUTO_INCREMENT → Integer

    @Column(name = "CUSTOMER_NAME", nullable = false, length = 255)
    private String customerName;

    @Column(name = "EMAIL", nullable = false, length = 255)
    private String email;

    @Column(name = "ORGANIZATION_NAME", length = 255)
    private String organizationName;

    @Column(name = "ROLE", length = 100)
    private String role;

    @Column(name = "COUNTRY", length = 100)
    private String country;

    @Column(name = "MOBILE", length = 20)
    private String mobile;

    @Column(name = "REASON", columnDefinition = "TEXT")
    private String reason;

}
