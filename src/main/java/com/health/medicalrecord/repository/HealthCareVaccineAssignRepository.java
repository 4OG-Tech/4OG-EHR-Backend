package com.health.medicalrecord.repository;

import com.health.model.entity.HealthCareVaccineAssign;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HealthCareVaccineAssignRepository extends JpaRepository<HealthCareVaccineAssign, String> {
    boolean existsByDoctorPartyIdAndVaccineName(String doctorPartyId, String vaccineName);

//    @Query("SELECT v FROM HealthCareVaccineAssign v " +
//    	       "WHERE v.doctorPartyId IN (:doctorPartyId) " +
//    	       "AND (" +
//    	       "LOWER(v.cvxCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
//    	       "LOWER(v.vaccineName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
//    	       "LOWER(v.description) LIKE LOWER(CONCAT('%', :search, '%'))" +
//    	       ") "+
//    	       "ORDER BY v.healthCareVaccineAssignId DESC")
//    	List<HealthCareVaccineAssign> searchByDoctorAndKeyword(
//    	        @Param("doctorPartyId") List<String> doctorPartyId,
//    	        @Param("search") String search);
    
    @Query(value = """
	    SELECT 
	        v.HEALTH_CARE_VACCINE_ASSIGN_ID,
	        v.DOCTOR_PARTY_ID,
	        v.CVX_CODE,
	        v.VACCINE_NAME,
	        CASE 
	            WHEN v.DESCRIPTION IS NOT NULL AND v.DESCRIPTION != '' 
	            THEN v.DESCRIPTION 
	            ELSE c.SHORT_DESCRIPTION 
	        END AS DESCRIPTION
	    FROM HEALTH_CARE_VACCINE_ASSIGN v
	    LEFT JOIN CVX c ON v.CVX_CODE = c.CVX_CODE
	    WHERE v.DOCTOR_PARTY_ID IN (:doctorPartyIds)
	      AND (
	         LOWER(v.CVX_CODE) LIKE LOWER(CONCAT('%', :search, '%')) OR
	         LOWER(v.VACCINE_NAME) LIKE LOWER(CONCAT('%', :search, '%')) OR
	         LOWER(
	           CASE 
	             WHEN v.DESCRIPTION IS NOT NULL AND v.DESCRIPTION != '' 
	             THEN v.DESCRIPTION 
	             ELSE c.SHORT_DESCRIPTION 
	           END
	         ) LIKE LOWER(CONCAT('%', :search, '%'))
	      )
	    ORDER BY v.HEALTH_CARE_VACCINE_ASSIGN_ID DESC
	""", nativeQuery = true)
	List<Object[]> findVaccineFavouriteList(
	    @Param("doctorPartyIds") List<String> doctorPartyIds,
	    @Param("search") String search);
    
	 @Query(value = """
			    SELECT 
			        v.HEALTH_CARE_VACCINE_ASSIGN_ID,
			        v.DOCTOR_PARTY_ID,
			        v.CVX_CODE,
			        v.VACCINE_NAME,
			        CASE 
			            WHEN v.DESCRIPTION IS NOT NULL AND v.DESCRIPTION != '' 
			            THEN v.DESCRIPTION 
			            ELSE c.SHORT_DESCRIPTION 
			        END AS DESCRIPTION
			    FROM HEALTH_CARE_VACCINE_ASSIGN v
			    LEFT JOIN CVX c ON v.CVX_CODE = c.CVX_CODE
			    WHERE v.DOCTOR_PARTY_ID IN (:doctorPartyIds)
			      AND (:labels IS NULL OR :labels = '' OR EXISTS (
				            SELECT 1 FROM MODULE_LABEL ml 
				            WHERE ml.MODULE_ASSIGN_ID = v.HEALTH_CARE_VACCINE_ASSIGN_ID 
				            AND ml.MODULE = 'VACCINE' 
				            AND ml.LABEL_ID IN (:labels)
				        ))
			    ORDER BY v.HEALTH_CARE_VACCINE_ASSIGN_ID DESC
			""", nativeQuery = true)
			List<Object[]> findVaccineLabelsFavouriteList(
			    @Param("doctorPartyIds") List<String> doctorPartyIds,@Param("labels") String labels);
			
	@Query("""
		    SELECT COUNT(v) > 0
		    FROM HealthCareVaccineAssign v
		    WHERE v.doctorPartyId = :doctorPartyId

		      AND (
		            (
		              :cvxCode IS NOT NULL
		              AND :cvxCode <> ''
		              AND LOWER(v.cvxCode) = LOWER(:cvxCode)
		              AND LOWER(v.vaccineName) = LOWER(:vaccineName)
		            )
		            OR
		            (
		              (:cvxCode IS NULL OR :cvxCode = '')
		              AND LOWER(v.description) = LOWER(:description)
		            )
		          )

		      AND (
		            :excludeId IS NULL
		            OR :excludeId = ''
		            OR v.healthCareVaccineAssignId <> :excludeId
		          )
		""")
		boolean existsDuplicate(
		    @Param("doctorPartyId") String doctorPartyId,
		    @Param("cvxCode") String cvxCode,
		    @Param("vaccineName") String vaccineName,
		    @Param("description") String description,
		    @Param("excludeId") String excludeId
		);

}
