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
@Table(name = "CLAIM_PLACE_OF_SERVICE_CODE")
@Data
public class ClaimPlaceOfServiceCode {
	 	
		@Id
	    @Column(name = "SERVICE_CODE")
	    private String serviceCode;

	    @Column(name = "NAME")
	    private String name;
	    
	    @Column(name = "DESCRIPTION")
	    private String descrition;
	    
	    @Column(name = "CREATED_STAMP")
	    @CreationTimestamp
	    private Timestamp createdDate;

	    @Column(name = "UPDATED_STAMP")
	    @UpdateTimestamp
	    private Timestamp updatedDate;
}
