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

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_CUSTOM_FORM_LIST_DATA")
@Data
public class HealthCareCustomFormListData extends Auditable{
 	@Id
    @Column(name = "HEALTH_CARE_FORM_LIST_DATA_ID", length = 20, nullable = false)
    private String healthCareFormListDataId; 

    @Column(name = "FORM_LIST_ID", length = 20, nullable = false)
    private String formListId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; 

    @Lob
    @Column(name = "FORM_DATA", columnDefinition = "JSON")
    private String formData;

    @Column(name = "FORM_TITLE", length = 255)
    private String formTitle; 

    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate;

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    @Column(name = "UPDATED_TIMESTAMP")
    private LocalDateTime updatedTimestamp; 

    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName; 
}
