package com.health.model.entity;

import java.io.Serializable;
import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@SuppressWarnings("serial")
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorDateIdCK implements Serializable {

    /**
     * The ID of the doctor, linked to the Party entity.
     */
    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;

    /**
     * The specific date being tracked for the doctor.
     */
    @Column(name = "DATE", nullable = false)
    private LocalDate date;
}
