package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Data
@Entity
@EqualsAndHashCode(callSuper = true)
@Table(name = "PARTY_RELATIONSHIP")
@EntityListeners(AuditingEntityListener.class)
@IdClass(PartyRelationshipIdCK.class) // ✅ Define Composite Key Class
public class PartyRelationship extends Auditable {

    @Id
    @Column(name = "PARTY_ID_FROM", length = 20, nullable = false)
    private String partyIdFrom;

    @Id
    @Column(name = "PARTY_ID_TO", length = 20, nullable = false)
    private String partyIdTo;

    @Id
    @Column(name = "ROLE_TYPE_ID_FROM", length = 20, nullable = false)
    private String roleTypeIdFrom;

    @Id
    @Column(name = "ROLE_TYPE_ID_TO", length = 20, nullable = false)
    private String roleTypeIdTo;

    @Id
    @Column(name = "FROM_DATE", nullable = false)
    private Timestamp fromDate;

    @ManyToOne
    @JoinColumns({
        @JoinColumn(name = "PARTY_ID_FROM", referencedColumnName = "PARTY_ID", insertable = false, updatable = false),
        @JoinColumn(name = "ROLE_TYPE_ID_FROM", referencedColumnName = "ROLE_TYPE_ID", insertable = false, updatable = false)
    })
    private PartyRole partyFromRole;

    @ManyToOne
    @JoinColumns({
        @JoinColumn(name = "PARTY_ID_TO", referencedColumnName = "PARTY_ID", insertable = false, updatable = false),
        @JoinColumn(name = "ROLE_TYPE_ID_TO", referencedColumnName = "ROLE_TYPE_ID", insertable = false, updatable = false)
    })
    private PartyRole partyToRole;

    @ManyToOne
    @JoinColumn(name = "STATUS_ID", referencedColumnName = "STATUS_ID", insertable = false, updatable = false)
    private StatusItem status;

    @ManyToOne
    @JoinColumn(name = "PARTY_RELATIONSHIP_TYPE_ID", referencedColumnName = "PARTY_RELATIONSHIP_TYPE_ID")
    private PartyRelationshipType relationshipType;

    @ManyToOne
    @JoinColumn(name = "SECURITY_GROUP_ID", referencedColumnName = "GROUP_ID", insertable = false, updatable = false)
    private SecurityGroup securityGroup;

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;
    
    @Column(name = "RELATIONSHIP_NAME", length = 100)
    private String relationshipName;

    @Column(name = "PERMISSIONS_ENUM_ID", length = 20)
    private String permissionsEnumId;

    @Column(name = "POSITION_TITLE", length = 100)
    private String positionTitle;

    @Column(name = "COMMENTS", length = 255)
    private String comments;
}