package com.health.medicalrecord.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.health.model.entity.HealthCareResults;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface HealthCareResultsRepository extends JpaRepository<HealthCareResults, String> {
	
	void deleteByHealthCareLaboratoryId(String healthCareLaboratoryId);
	
	boolean existsByHealthCareLaboratoryId(String healthCareLaboratoryId);
	
	//List<HealthCareResults> findByHealthCareLaboratoryId(String healthCareLaboratoryId);
	
	@Query(value = """
	    SELECT 
	        r.HEALTH_CARE_RESULT_ID,
	        r.RESULT,
	        r.RESULT_UNIT,
	        r.REFERENCE_RANGE,
	        r.ABNORMAL,
	        r.HEALTH_CARE_LABORATORY_ID,
	        r.RESULT_LOINC_NUM,
	        r.TEST_CODE,
	        CASE 
	            WHEN r.SHORT_DESCRIPTION IS NOT NULL AND r.SHORT_DESCRIPTION != '' 
	            THEN r.SHORT_DESCRIPTION 
	            ELSE l.LONG_COMMON_NAME 
	        END AS SHORT_DESCRIPTION,
	        r.DESCRIPTION,
	        r.FROM_DATE,
	        r.HEALTH_CARE_VISIT_ID,
	        r.PARTY_ID,
	        DATE_FORMAT(r.CREATED_STAMP, '%Y-%m-%d %r') AS CREATED_STAMP,
			DATE_FORMAT(r.LAST_UPDATED_STAMP, '%Y-%m-%d %r') AS LAST_UPDATED_STAMP,
			r.USER_FULLNAME
	    FROM HEALTH_CARE_RESULTS r
	    LEFT JOIN LOINC l ON r.RESULT_LOINC_NUM = l.LOINC_NUM
	    WHERE r.HEALTH_CARE_LABORATORY_ID = :labId
	    ORDER BY r.TEST_ORDER
	""", nativeQuery = true)
	List<Object[]> findResultsByLabId(@Param("labId") String labId);
	
	List<HealthCareResults> findByHealthCareVisitId(String visitId);
	//void deleteByHealthCareLaboratoryIdEntity(HealthCareLaboratory healthCareLaboratoryId);
		
	 @Query("""
		    SELECT 
		        l.healthCareLaboratoryId,
		        l.healthCareVisit.healthCareVisitId,
		        l.patient.partyId,
		        l.doctorPartyId,
		        r.healthCareResultId,
		        r.description,
		        r.result,
		        r.resultUnit,
		        r.resultLoincNum,
		        r.referenceRange,
		        r.abnormal,
		        r.shortDescription,
		        DATE_FORMAT(r.createdStamp, '%Y-%m-%d %r') AS createdStamp,
                DATE_FORMAT(r.lastUpdatedStamp, '%Y-%m-%d %r') AS lastUpdatedStamp,
		        r.userFullName
		    FROM HealthCareLaboratory l
		    JOIN HealthCareResults r ON r.healthCareLaboratory = l
		    WHERE l.healthCareVisit.healthCareVisitId = :visitId AND (l.testOrder = 'MULTI_VITAL' OR l.testOrder = 'VITAL')
		    ORDER BY l.healthCareLaboratoryId ASC
		""")
		List<Object[]> findVitalsData(@Param("visitId") String visitId);

	    boolean existsByHealthCareVisitId(String visitId);
	    
	    
	    @Query(value = """
	    	    SELECT DISTINCT l.HEALTH_CARE_LABORATORY_ID
	    	    FROM HEALTH_CARE_LABORATORY l
	    	    JOIN HEALTH_CARE_RESULTS r ON r.HEALTH_CARE_LABORATORY_ID = l.HEALTH_CARE_LABORATORY_ID
	    	    WHERE l.PARTY_ID = :patientPartyId
	    	      AND ((:healthCareVisitId IS NULL OR :healthCareVisitId = '') OR l.HEALTH_CARE_VISIT_ID < :healthCareVisitId)
	    	      AND (
	    	          LOWER(r.DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
	    	          LOWER(r.RESULT) LIKE LOWER(CONCAT('%', :search, '%')) OR
	    	          LOWER(r.RESULT_UNIT) LIKE LOWER(CONCAT('%', :search, '%'))
	    	      )
	    	    ORDER BY l.HEALTH_CARE_LABORATORY_ID DESC
	    	    """,
	    	    countQuery = """
	    	    SELECT COUNT(DISTINCT l.HEALTH_CARE_LABORATORY_ID)
	    	    FROM HEALTH_CARE_LABORATORY l
	    	    JOIN HEALTH_CARE_RESULTS r ON r.HEALTH_CARE_LABORATORY_ID = l.HEALTH_CARE_LABORATORY_ID
	    	    WHERE l.PARTY_ID = :patientPartyId
	    	      AND ((:healthCareVisitId IS NULL OR :healthCareVisitId = '') OR l.HEALTH_CARE_VISIT_ID < :healthCareVisitId)
	    	      AND (
	    	          LOWER(r.DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
	    	          LOWER(r.RESULT) LIKE LOWER(CONCAT('%', :search, '%')) OR
	    	          LOWER(r.RESULT_UNIT) LIKE LOWER(CONCAT('%', :search, '%'))
	    	      )
	    	    """,
	    	    nativeQuery = true)
	    	Page<String> findDistinctLabIdsByPatient(@Param("patientPartyId") String patientPartyId,
	    	                                         @Param("healthCareVisitId") String visitId,
	    	                                         @Param("search") String search,
	    	                                         Pageable pageable);

	    @Query(value = """
	    	    SELECT 
	    	        l.HEALTH_CARE_LABORATORY_ID,
	    	        l.HEALTH_CARE_VISIT_ID,
	    	        l.PARTY_ID,
	    	        l.DOCTOR_PARTY_ID,
	    	        r.HEALTH_CARE_RESULT_ID,
	    	        r.DESCRIPTION,
	    	        r.RESULT,
	    	        r.RESULT_UNIT,
	    	        r.RESULT_LOINC_NUM,
	    	        r.REFERENCE_RANGE,
	    	        r.ABNORMAL,
	    	        r.SHORT_DESCRIPTION
	    	    FROM HEALTH_CARE_LABORATORY l
	    	    JOIN HEALTH_CARE_RESULTS r ON r.HEALTH_CARE_LABORATORY_ID = l.HEALTH_CARE_LABORATORY_ID
	    	    WHERE l.HEALTH_CARE_LABORATORY_ID IN (:labIds) 
	    	    ORDER BY l.HEALTH_CARE_LABORATORY_ID DESC
	    	    """, nativeQuery = true)
	    	List<Object[]> findVitalsByLabIds(@Param("labIds") List<String> labIds);


	        
	        @Transactional
	        @Modifying
	        @Query("DELETE FROM HealthCareResults h WHERE h.healthCareVisitId = :visitId")
	        void deleteByVisitId(@Param("visitId") String visitId);

    List<HealthCareResults> findAllByHealthCareLaboratoryId(String healthCareLaboratoryId);

}
