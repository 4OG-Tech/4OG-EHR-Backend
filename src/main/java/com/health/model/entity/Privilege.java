package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "PRIVILEGES")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Privilege {
    
    @Id
    @Column(name = "PRIVILEGE_ID", length = 10)
    private String privilegeId;

    @Column(name = "PRIVILEGE_NAME", length = 50, unique = true, nullable = false)
    private String privilegeName;
}
