package com.health.model.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;

import lombok.Getter;
import lombok.Setter;

/**
 * Abstract base class to handle common time stamp fields.
 * Entities extending this class will inherit time stamp tracking.
 */
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
@Getter
@Setter
public class Auditable {

	@LastModifiedDate
    @Column(name = "LAST_UPDATED_STAMP")
    private LocalDateTime lastUpdatedStamp;

    @LastModifiedDate
    @Column(name = "LAST_UPDATED_TX_STAMP")
    private LocalDateTime lastUpdatedTxStamp;

    @CreatedDate
    @Column(name = "CREATED_STAMP")
    private LocalDateTime createdStamp;

    @CreatedDate
    @Column(name = "CREATED_TX_STAMP")
    private LocalDateTime createdTxStamp;
}