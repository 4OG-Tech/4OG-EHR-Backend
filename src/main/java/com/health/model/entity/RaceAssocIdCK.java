package com.health.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
public class RaceAssocIdCK implements Serializable {

	private static final long serialVersionUID = 1L;
        
        @Column(name = "RACE_CODE", length = 15, nullable = false)
        private String raceCode;
        
        @Column(name = "RACE_CODE_TO", length = 15, nullable = false)
        private String raceCodeTo;
}
