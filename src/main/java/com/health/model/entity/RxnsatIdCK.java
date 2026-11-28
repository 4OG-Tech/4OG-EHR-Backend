package com.health.model.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class RxnsatIdCK implements Serializable {

    private static final long serialVersionUID = 1L; // Ensure proper serialization

    private String rxcui;
    private String atn;
    private String sab;
}
