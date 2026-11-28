package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "RCM_ENROLLMENT_FORM")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class RcmEnrollmentForm extends Auditable {

    @Id
    @Column(name = "ENROLLMENT_FORM_ID", length = 20, nullable = false)
    private String enrollmentFormId;

    @Column(name = "PARTY_ID_FROM", length = 10)
    private String partyIdFrom;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "FIRST_NAME", length = 100)
    private String firstName;

    @Column(name = "LAST_NAME", length = 100)
    private String lastName;
    
    @Column(name = "USER_LOGIN_ID", length = 50)
    private String userLoginId;
    
    @Column(name = "NPI_NUMBER", length = 50)
    private String npiNumber;

    @Column(name = "ADDRESS1", length = 255)
    private String address1;

    @Column(name = "ADDRESS2", length = 255)
    private String address2;

    @Column(name = "CITY", length = 50)
    private String city;

    @Column(name = "STATE_PROVINCE_GEO_ID", length = 10)
    private String stateProvinceGeoId;

    @Column(name = "POSTAL_CODE", length = 20)
    private String postalCode;

    @Column(name = "COUNTRY_GEO_ID", length = 10)
    private String countryGeoId;
    
    @Column(name = "STATUS_ID", length = 50)
    private String statusId;

}
