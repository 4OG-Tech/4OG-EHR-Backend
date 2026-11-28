package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Composite primary key class for UserLoginSecurityGroup entity.
 */
@Embeddable
@Data // Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Default constructor
@AllArgsConstructor // Constructor with all fields
public class UserLoginSecurityGroupIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "USER_LOGIN_ID", length = 250, nullable = false)
    private String userLoginId; // Primary key - Foreign key reference to USER_LOGIN

    @Column(name = "GROUP_ID", length = 20, nullable = false)
    private String groupId; // Primary key - Foreign key reference to SECURITY_GROUP

    @Column(name = "FROM_DATE", nullable = false)
    private Date fromDate; // Primary key - Start date of the security group association
}
