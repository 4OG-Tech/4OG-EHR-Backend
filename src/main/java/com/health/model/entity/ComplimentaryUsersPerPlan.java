package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing complimentary users allowed per plan.
 */
@Entity
@Table(name = "COMPLIMENTARY_USERS_PER_PLAN")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplimentaryUsersPerPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false, unique = true)
    private Long id;
    
    @Column(name = "PLAN_NAME", length = 50, nullable = false, unique = true)
    private String planName;
    
    @Column(name = "COMPLIMENTARY_USERS", nullable = false)
    private int complimentaryUsers;
}
