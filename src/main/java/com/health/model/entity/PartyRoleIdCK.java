package com.health.model.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

@SuppressWarnings("serial")
@Data
@NoArgsConstructor
public class PartyRoleIdCK implements Serializable {
    private String partyId;
    private String roleTypeId;
}
