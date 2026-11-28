package com.health.model.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "MODULE_LABEL")
@Data
@EqualsAndHashCode(callSuper = true)
public class ModuleLabel extends Auditable {

    /** Module associated with the label. */
	@EmbeddedId
    private ModuleLabelIdCK id;

}

