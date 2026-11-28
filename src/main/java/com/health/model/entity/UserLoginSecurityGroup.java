package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

/**
 * Entity class representing the USER_LOGIN_SECURITY_GROUP table.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USER_LOGIN_SECURITY_GROUP")
@EqualsAndHashCode(callSuper = true)
public class UserLoginSecurityGroup extends Auditable{

    @EmbeddedId
    private UserLoginSecurityGroupIdCK id; // Composite key reference

    @Column(name = "THRU_DATE")
    private Date thruDate; // End date of the security group association
    
    @ManyToOne
    @JoinColumn(name = "USER_LOGIN_ID", referencedColumnName = "USER_LOGIN_ID", insertable = false, updatable = false)
    private UserLogin userLogin;

    @ManyToOne
    @JoinColumn(name = "GROUP_ID", referencedColumnName = "GROUP_ID", insertable = false, updatable = false)
    private SecurityGroup securityGroup;


}
