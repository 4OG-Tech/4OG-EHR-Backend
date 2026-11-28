package com.health.medicalrecord.repository;

import com.health.model.entity.ReferAssign;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HealthCareReferAssignRepository extends JpaRepository<ReferAssign, String> {
	@Query("""
		    SELECT r FROM ReferAssign r
		    WHERE r.doctorParty.partyId IN (:doctorPartyId)
		    AND (
		        LOWER(r.referredToPartyId) LIKE LOWER(CONCAT(:search, '%')) OR
                LOWER(REPLACE(r.name, ' ', '')) LIKE LOWER(CONCAT('%', REPLACE(:search, ' ', ''), '%')) OR
		        LOWER(r.email) LIKE LOWER(CONCAT('%', :search, '%')) OR
		        LOWER(REPLACE(CONCAT(r.mobileCountryCode, r.phone), ' ', '')) LIKE LOWER(CONCAT(REPLACE(:search, ' ', ''), '%')) OR
		        LOWER(r.notes) LIKE LOWER(CONCAT('%', :search, '%'))
		    )
		    ORDER BY r.referAssignId DESC
		""")
		List<ReferAssign> searchReferAssignmentsByDoctorId(
		    @Param("doctorPartyId")  List<String> doctorPartyId,
		    @Param("search") String search
		);
	
		@Query(value = """
		    	    SELECT * 
		    	    FROM REFER_ASSIGN h
		    	    WHERE h.DOCTOR_PARTY_ID IN (:doctorPartyIds)
		    	      AND (
		    	            :labels IS NULL
		    	            OR :labels = ''
		    	            OR EXISTS (
		    	                SELECT 1 
		    	                FROM MODULE_LABEL ml
		    	                WHERE ml.MODULE_ASSIGN_ID = h.REFER_ASSIGN_ID
		    	                  AND ml.MODULE = 'REFER'
		    	                  AND ml.LABEL_ID = :labels
		    	            )
		    	          )
		    	    ORDER BY h.REFER_ASSIGN_ID DESC
		    	""", nativeQuery = true)
		    	List<ReferAssign> searchReferAssignmentsLabelsByDoctorId(
		    	        @Param("doctorPartyIds") List<String> doctorPartyIds,
		    	        @Param("labels") String labels
		    	);

	boolean existsByEmailAndDoctorPartyId(String email, String doctorPartyId);

}
