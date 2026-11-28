package com.health.model.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InvoiceRoleIdCK implements Serializable {
    private String invoiceId;
    private String partyId;
    private String roleTypeId;
}
