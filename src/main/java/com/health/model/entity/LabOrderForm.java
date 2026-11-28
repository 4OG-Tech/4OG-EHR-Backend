package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "LABORDER_FORM")
@Data

public class LabOrderForm {
    
    @Id
    @Column(name = "LABORDER_FORM_ID", length = 20, nullable = false)
    private String labOrderFormId;

    @Column(name = "PARTY_ID_FROM", length = 10, nullable = false)
    private String partyIdFrom;

    @Column(name = "PARTY_ID_TO", length = 20, nullable = false)
    private String partyIdTo;

    @Column(name = "FIRST_NAME", length = 100, nullable = false)
    private String firstName;

    @Column(name = "LAST_NAME", length = 100, nullable = false)
    private String lastName;

    @Column(name = "EMAIL_ID", length = 50, nullable = false)
    private String emailId;

    @Column(name = "NPI", length = 50, nullable = false)
    private String npi;

    @Column(name = "LAB_ORDER_STATUS", length = 50)
    private String labOrderStatus;
    
    @Column(name = "LAB_NAME", length = 50)
    private String labName;
    
}
