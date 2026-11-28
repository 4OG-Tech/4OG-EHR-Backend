package com.health.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class PartyLabelIdCK implements Serializable{

	private static final long serialVersionUID = 1L;
	
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "LABEL_ID", length = 20, nullable = false)
    private String labelId;

    @Column(name = "MODULE", length = 20, nullable = false)
    private String module;

    @Column(name = "LABEL", length = 30, nullable = false)
    private String label;
	
}
