package com.health.common.repository;

import com.health.medicalrecord.dto.HealthCareVisitReasonResponseDTO;
import com.health.model.entity.HealthCareVisitReason;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface HealthCareVisitReasonRepository extends JpaRepository<HealthCareVisitReason, String> {

	@Query("SELECT hcv FROM HealthCareVisitReason hcv " +
		       "WHERE hcv.visit.healthCareVisitId = :visitId " +
		       "AND hcv.diagnosis IS NULL " +
		       "AND hcv.episode IS NULL " +
		       "AND hcv.symptom IS NULL " +
		       "AND hcv.goal IS NULL " +
		       "AND hcv.device IS NULL")
	Optional<HealthCareVisitReason> findByVisit_HealthCareVisitId(@Param("visitId") String visitId);
	
	@Query("SELECT hcv FROM HealthCareVisitReason hcv " +
	        "WHERE hcv.visit.healthCareVisitId = :visitId " +
	        "AND hcv.diagnosis IS NULL " +
	        "AND hcv.episode IS NULL " +
	        "AND hcv.symptom IS NULL " +
	        "AND hcv.goal IS NULL " +
	        "AND hcv.device IS NULL " +
	        "ORDER BY hcv.createdStamp DESC")
	 List<HealthCareVisitReason> findLatestByVisitIdWithNullFields(
	     @Param("visitId") String visitId, Pageable pageable);

	
	@Query("SELECT h.id,h.visit.healthCareVisitId FROM HealthCareVisitReason h WHERE h.diagnosis.healthCareDiagnosisId = :diagnosisId")
	List<Object[]> findVisitReasonIdByDiagnosisId(@Param("diagnosisId") String diagnosisId);
	
	@Query("SELECT vr.id, vr.visit.healthCareVisitId FROM HealthCareVisitReason vr WHERE vr.symptom.healthCareSymptomId = :symptomId")
    List<Object[]> findVisitReasonIdAndVisitIdBySymptomId(@Param("symptomId") String symptomId);
	
    @Query("SELECT vr.id, vr.visit.healthCareVisitId FROM HealthCareVisitReason vr WHERE vr.device.healthCareDeviceId = :deviceId")
    List<Object[]> findVisitReasonIdAndVisitIdByDeviceId(@Param("deviceId") String deviceId);

    @Modifying
    @Transactional
    @Query("DELETE FROM HealthCareVisitReason r WHERE r.visit.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);  
    
//    @Query("SELECT new com.health.medicalrecord.dto.HealthCareVisitReasonResponseDTO(" +
//    	       "hcv.visit.healthCareVisitId, " +
//    	       "hcv.id, " +
//    	       "hcv.triage, " +
//    	       "hcv.triageDesc, " +
//    	       "hcv.description, " +
//    	       "hcv.historyOfPresentIllness) " +
//    	       "FROM HealthCareVisitReason hcv " +
//    	       "WHERE hcv.visit.healthCareVisitId = :visitId " +
//    	       "AND hcv.diagnosis IS NULL " +
//    	       "AND hcv.episode IS NULL " +
//    	       "AND hcv.symptom IS NULL " +
//    	       "AND hcv.goal IS NULL " +
//    	       "AND hcv.device IS NULL")
//    List<HealthCareVisitReasonResponseDTO> findVisitReasonByHealthCareVisitId(@Param("visitId") String visitId);
    
    @Query("SELECT new com.health.medicalrecord.dto.HealthCareVisitReasonResponseDTO(" +
            "hcv.visit.healthCareVisitId, " +
            "hcv.id, " +
            "hcv.triage, " +
            "hcv.triageDesc, " +
            "hcv.description, " +
            "hcv.historyOfPresentIllness,"+
            "hcv.userFullName, "+ 
            "hcv.createdStamp, " + 
            "hcv.lastUpdatedStamp) " +
            "FROM HealthCareVisitReason hcv " +
            "WHERE hcv.visit.healthCareVisitId = :visitId " +
            "AND hcv.diagnosis IS NULL " +
            "AND hcv.episode IS NULL " +
            "AND hcv.symptom IS NULL " +
            "AND hcv.goal IS NULL " +
            "AND hcv.device IS NULL " +
            "ORDER BY hcv.createdStamp DESC")
     List<HealthCareVisitReasonResponseDTO> findLatestVisitReasonByHealthCareVisitId(
             @Param("visitId") String visitId, Pageable pageable);

    
    List<HealthCareVisitReason> findAllByVisit_HealthCareVisitId(String healthCareVisitId);
    
    @Query(
            value = "SELECT HEALTH_CARE_VISIT_ID, PARTY_ID " +
                    "FROM HEALTH_CARE_VISIT " +
                    "WHERE HEALTH_CARE_VISIT_ID IN ( " +
                    "SELECT HEALTH_CARE_VISIT_ID " +
                    "FROM HEALTH_CARE_VISIT_REASON " +
                    "WHERE HEALTH_CARE_VISIT_REASON_ID = :healthCareVisitReasonId)",
            nativeQuery = true
        )
        List<Object[]> findVisitsByVisitReasonId(@Param("healthCareVisitReasonId") String healthCareVisitReasonId);

}