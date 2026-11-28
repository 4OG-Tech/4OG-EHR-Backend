package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "PLAN_PRIVILEGE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(PlanPrivilegeIdCK.class) // Composite Key
public class PlanPrivilege {

    @Id
    @Column(name = "PLAN_NAME", length = 50)
    private String planName;
    
    @Id
    @Column(name = "PRIVILEGE_ID", nullable = false, length = 50)
    private String privilegeId;

    @ManyToOne
    @JoinColumn(name = "PRIVILEGE_ID", referencedColumnName = "PRIVILEGE_ID")
    private Privilege privilege;
}
