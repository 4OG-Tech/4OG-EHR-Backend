package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entity class representing billing categories.
 */
@Data
@Entity
@Table(name = "BILLING_CATEGORIES")
public class BillingCategory {

    /**
     * Unique identifier for the billing category.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CATEGORY_ID", nullable = false)
    private Integer categoryId;

    /**
     * Name of the billing category.
     */
    @Column(name = "CATEGORY_NAME", length = 255, nullable = false)
    private String categoryName;
}

