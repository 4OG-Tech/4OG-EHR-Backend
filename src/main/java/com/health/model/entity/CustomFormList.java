package com.health.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CUSTOM_FORM_LIST") 
@EqualsAndHashCode(callSuper = true)
public class CustomFormList extends Auditable {

    @Id
    @Column(name = "FORM_ID", nullable = false, length = 20)
    private String formId;
  
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate;
   
    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    @Column(name = "FORM_TITLE", length = 255)
    private String formTitle;
    
    @Lob
    @Column(name = "FORM_CODE", columnDefinition = "JSON")
    private String formCode;
    
    @Lob
    @Column(name = "FORM_DATA", columnDefinition = "JSON")
    private String formData;
    
}