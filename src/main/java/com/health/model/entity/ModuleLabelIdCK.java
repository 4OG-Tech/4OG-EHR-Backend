package com.health.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class ModuleLabelIdCK implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
    @Column(name = "MODULE", length = 20, nullable = false)
    private String module;

    @Column(name = "MODULE_ASSIGN_ID", length = 20, nullable = false)
    private String moduleAssignId;

    @Column(name = "LABEL_ID", length = 20, nullable = false)
    private String labelId;
}
