package com.health.medicalrecord.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareDrugOrderTransaction;

@Repository
public interface HealthCareDrugOrderTransactionRepository extends JpaRepository<HealthCareDrugOrderTransaction, String> {
	
    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCareDrugOrderTransaction h WHERE h.healthCareDeliveryId = :deliveryId")
    void deleteByDeliveryId(@Param("deliveryId") String deliveryId);
}
