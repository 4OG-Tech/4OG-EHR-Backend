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
@Table(name = "ROLE_PRIVILEGE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(RolePrivilegeIdCK.class) // Composite Key
public class RolePrivilege {

    @Id
    @Column(name = "ROLE_NAME", length = 50)
    private String roleName;

    @Id
    @Column(name = "PRIVILEGE_ID", length = 50,  nullable = false)
    private String privilegeId;
    
    @ManyToOne
    @JoinColumn(name = "PRIVILEGE_ID", referencedColumnName = "PRIVILEGE_ID")
    private Privilege privilege;
}