package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.Data;

/**
 * Composite key class for SecurityGroupPermission entity.
 * Represents the primary key consisting of GROUP_ID and PERMISSION_ID.
 */
@Data
@Embeddable
public class SecurityGroupPermissionIdCK implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
     * The unique ID of the security group.
     */
    @Column(name = "GROUP_ID", nullable = false, length = 20)
    private String groupId;

    /**
     * The unique ID of the permission assigned to the security group.
     */
    @Column(name = "PERMISSION_ID", nullable = false, length = 60)
    private String permissionId;
}
