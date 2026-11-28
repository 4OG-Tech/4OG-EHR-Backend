package com.health.medicalrecord.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.health.model.entity.HealthCareLabTestOrder;

@Repository
public interface HealthCareLabTestOrderRepository extends JpaRepository<HealthCareLabTestOrder, String> {
	//Optional<HealthCareLabTestOrder> findByHealthCareVisitId(String healthCareVisitId);
	
	Optional<HealthCareLabTestOrder> findByHealthCareVisitIdAndStatus(String healthCareVisitId, String status);
	
    List<HealthCareLabTestOrder> findByHealthCareLabTestOrderIdIn(List<String> ids);

    List<HealthCareLabTestOrder> findAllByHealthCareVisitId(String healthCareVisitId);

    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCareLabTestOrder h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);

}