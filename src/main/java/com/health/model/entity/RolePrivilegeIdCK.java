package com.health.model.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@SuppressWarnings("serial")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePrivilegeIdCK  implements Serializable {
    private String roleName;
    private String privilegeId;
}