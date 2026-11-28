package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * Entity class representing the ADMIN_USER_LIST table. Eagle-eye
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "ADMIN_USER_LIST")
@Data // Generates getters, setters, equals, hashCode, and toString methods
public class AdminUserList extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "USER_LOGIN_ID", length = 100, nullable = false)
    private String userLoginId; // Primary Key - User Login ID

    @Column(name = "PASSWORD", length = 60)
    private String password; // Password for admin authentication

    @Column(name = "AUTHORIZE_STATUS", length = 20)
    private String authorizeStatus; // Authorization Status

}
