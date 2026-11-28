package com.health.medicalrecord.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HealthCareCustomFormListData;

@Repository
public interface HealthCareCustomFormListDataRepository extends JpaRepository<HealthCareCustomFormListData, String> {
	
		
	@Query("SELECT hc FROM HealthCareCustomFormListData hc WHERE hc.healthCareVisitId = :visitId")
	List<HealthCareCustomFormListData> getFormsByVisitId(@Param("visitId") String visitId);


	
}
