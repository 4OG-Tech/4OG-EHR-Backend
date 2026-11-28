package com.health.model.entity;

import java.sql.Timestamp;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name="CLAIM_ATTACHMENT")
@Data

public class ClaimAttachment {
	 	
		@Id
	    @Column(name = "CLAIM_ATTACHMENT_ID")
	    private String claimAttachmentId;

	    @Column(name = "CLAIM_ID")
	    private String claimId;
	    
	    @Column(name = "DATA_SOURCE_ID")
	    private String dataSourceId;
	    
	    @Column(name = "PARTY_ID_FROM")
	    private String partyIdFrom;

	    @Column(name = "PARTY_ID_TO")
	    private String partyIdTo;

	    @Column(name = "TRACE_ID")
	    private String traceId;

	    @Column(name = "ATTACHMENT_NAME")
	    private String attachmentName;
	    
	    @Column(name = "ATTACHMENT_STATUS")
	    private String attachmentStatus;

	    @Column(name = "CREATED_STAMP", updatable = false)
	    @CreationTimestamp
	    private Timestamp createdStamp;

	    @Column(name = "UPDATED_STAMP")
	    @UpdateTimestamp
	    private Timestamp updatedStamp;
}
