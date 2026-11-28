package com.health.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class PartyFeaturePriceIdCK implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
    @Column(name = "PARTY_ID_FROM", length = 10, nullable = false)
    private String partyIdFrom;

    @Column(name = "PARTY_ID_TO", length = 10, nullable = false)
    private String partyIdTo;

    @Column(name = "FEATURE_ID", length = 25, nullable = false)
    private String featureId;
    
    @Column(name = "COUNTRY_GEO_ID", length = 5, nullable = false)
    private String countryGeoId;
}
