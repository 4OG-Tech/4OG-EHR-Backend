package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entity class representing the "usa_user_token" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USA_USER_TOKEN")
public class UsaUserToken extends Auditable {

    /** Primary key representing the token ID */
    @Id
    @Column(name = "TOKEN_ID", length = 250, nullable = false)
    private String tokenId;

    /** Foreign key reference to PARTY_ID */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    /** Token data stored as medium text */
    @Lob
    @Column(name = "TOKEN_DATA")
    private String tokenData;

    /** Status type of the token */
    @Column(name = "STATUS_TYPE", length = 20)
    private String statusType;

}
