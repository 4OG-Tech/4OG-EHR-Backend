package com.health.common.repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareVisitStatus;
import com.health.model.entity.HealthCareVisitStatusIdCK;

@Repository
public interface HealthCareVisitStatusRepository extends JpaRepository<HealthCareVisitStatus, HealthCareVisitStatusIdCK> {
	
	@Query("SELECT h.id.statusId FROM HealthCareVisitStatus h WHERE h.id.healthCareVisitId = :visitId")
    String findStatusIdByVisitId(@Param("visitId") String visitId);
	
//	@Modifying
//	@Query("UPDATE HealthCareVisitStatus h SET h.id.statusId = :newStatus, h.id.statusDate = :statusDate WHERE h.id.healthCareVisitId = :visitId")
//	void updateStatusByVisitId(@Param("visitId") String visitId, @Param("newStatus") String newStatus, @Param("statusDate") Timestamp statusDate);

	@Modifying
	@Query("""
	    UPDATE HealthCareVisitStatus h 
	    SET 
	        h.id.statusId = :newStatus, 
	        h.id.statusDate = :statusDate,
	        h.lastUpdatedStamp = CURRENT_TIMESTAMP,
	        h.lastUpdatedTxStamp = CURRENT_TIMESTAMP
	    WHERE h.id.healthCareVisitId = :visitId
	""")
	void updateStatusByVisitId(
	    @Param("visitId") String visitId,
	    @Param("newStatus") String newStatus,
	    @Param("statusDate") Timestamp statusDate
	);

	
	@Query("SELECT h FROM HealthCareVisitStatus h WHERE h.id.healthCareVisitId = :visitId")
	List<HealthCareVisitStatus> findByVisitId(@Param("visitId") String visitId);
	
    @Modifying
    @Transactional
    @Query("DELETE FROM HealthCareVisitStatus s WHERE s.id.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);

}
