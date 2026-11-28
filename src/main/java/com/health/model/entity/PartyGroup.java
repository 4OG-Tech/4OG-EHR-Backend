package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_GROUP")
@RequiredArgsConstructor
public class PartyGroup extends Auditable {

    @Id
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;	
    
    @OneToOne(fetch = FetchType.LAZY) // Use OneToOne since PARTY_ID is the same as Party // Since PARTY_ID is the primary key, use OneToOne instead of ManyToOne
    @MapsId  // PARTY_ID is both PK and FK
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Party party;

    @Column(name = "GROUP_NAME", length = 100)
    private String groupName;

    @Column(name = "GROUP_NAME_LOCAL", length = 100)
    private String groupNameLocal;

    @Column(name = "OFFICE_SITE_NAME", length = 100)
    private String officeSiteName;

    @Column(name = "ANNUAL_REVENUE", precision = 18, scale = 2)
    private BigDecimal annualRevenue;

    @Column(name = "NUM_EMPLOYEES", precision = 20)
    private BigDecimal numEmployees;

    @Column(name = "TICKER_SYMBOL", length = 10)
    private String tickerSymbol;

    @Column(name = "COMMENTS", length = 255)
    private String comments;

    @Column(name = "LOGO_IMAGE_URL", length = 255)
    private String logoImageUrl;
    
}
