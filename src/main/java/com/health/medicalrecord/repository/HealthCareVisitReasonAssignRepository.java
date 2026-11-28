package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareStatusAssign;
import com.health.model.entity.HealthCareVisitReasonAssign;

@Repository
public interface HealthCareVisitReasonAssignRepository extends JpaRepository<HealthCareVisitReasonAssign, String> {
	
	//Without Pagination
	@Query("""
		    SELECT h FROM HealthCareVisitReasonAssign h 
		    WHERE (:searchString = '' OR LOWER(h.visitReason) LIKE LOWER(CONCAT('%', :searchString, '%')))
		      AND h.doctorPartyId IN (:doctorPartyIds)
		      ORDER BY h.id DESC
		""")
		List<HealthCareVisitReasonAssign> findFavouriteVisitReason(
		    @Param("doctorPartyIds") List<String> doctorPartyIds,
		    @Param("searchString") String searchString
		);
	
	@Query(value = """
    	    SELECT * 
    	    FROM HEALTH_CARE_VISIT_REASON_ASSIGN h
    	    WHERE h.DOCTOR_PARTY_ID IN (:doctorPartyIds)
    	      AND (
    	            :labels IS NULL
    	            OR :labels = ''
    	            OR EXISTS (
    	                SELECT 1 
    	                FROM MODULE_LABEL ml
    	                WHERE ml.MODULE_ASSIGN_ID = h.HEALTH_CARE_VISIT_REASON_ASSIGN_ID
    	                  AND ml.MODULE = 'VISIT_REASON'
    	                  AND ml.LABEL_ID = :labels
    	            )
    	          )
    	    ORDER BY h.HEALTH_CARE_VISIT_REASON_ASSIGN_ID DESC
    	""", nativeQuery = true)
    	List<HealthCareVisitReasonAssign> findFavouriteLabelsVisitReason(
    	        @Param("doctorPartyIds") List<String> doctorPartyIds,
    	        @Param("labels") String labels
    	);
	
	@Query("""
		    SELECT CASE WHEN COUNT(h) > 0 THEN TRUE ELSE FALSE END
		    FROM HealthCareVisitReasonAssign h
		    WHERE h.doctorPartyId = :doctorPartyId
		      AND h.triage = :triage
		      AND (:triage != 'Custom' OR h.triageDesc = :triageDesc)
		""")
		boolean existsByTriage(
		    @Param("doctorPartyId") String doctorPartyId,
		    @Param("triage") String triage,
		    @Param("triageDesc") String triageDesc
		);

		@Query("""
		    SELECT CASE WHEN COUNT(h) > 0 THEN TRUE ELSE FALSE END
		    FROM HealthCareVisitReasonAssign h
		    WHERE h.doctorPartyId = :doctorPartyId
		      AND h.triage = :triage
		      AND (:triage != 'Custom' OR h.triageDesc = :triageDesc)
		      AND h.id <> :excludeId
		""")
		boolean existsByTriageAndIdNot(
		    @Param("doctorPartyId") String doctorPartyId,
		    @Param("triage") String triage,
		    @Param("triageDesc") String triageDesc,
		    @Param("excludeId") String excludeId
		);

}
