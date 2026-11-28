package com.health.medicalrecord.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.health.model.entity.LabEmailAssign;

public interface HealthCareLabEmailAssignRepository extends JpaRepository<LabEmailAssign, String> {
	
    boolean existsByLabIdAndHealthCareVisitId(String labId, String healthCareVisitId);
    
    void deleteByHealthCareVisitId(String healthCareVisitId);

	
}
	