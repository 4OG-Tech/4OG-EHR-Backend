package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareLoincAssign;

@Repository
public interface HealthCareLoincAssignRepository extends JpaRepository<HealthCareLoincAssign, String> {
	
//	@Query("SELECT a FROM HealthCareLoincAssign a WHERE a.doctorPartyId = :doctorId AND LOWER(a.shortDescription) LIKE LOWER(CONCAT('%', :search, '%'))")
//	List<HealthCareLoincAssign> findByDoctorAndShortDescriptionLike(@Param("doctorId") String doctorId, @Param("search") String search);
	
	@Query(value = """
		    SELECT COUNT(*) FROM HEALTH_CARE_LOINC_ASSIGN 
		    WHERE DOCTOR_PARTY_ID = :doctorId
		      AND (
		        (:loincNum IS NOT NULL AND LOINC_NUM = :loincNum)
		        OR (:loincNum IS NULL AND LOINC_NUM IS NULL AND LOWER(SHORT_DESCRIPTION) = LOWER(:shortDescription))
		      )
		""", nativeQuery = true)
		long checkDuplicateFavoriteLab(
		    @Param("doctorId") String doctorId,
		    @Param("loincNum") String loincNum,
		    @Param("shortDescription") String shortDescription
		);

	
//	@Query(value = """
//		    SELECT 
//		        HEALTH_CARE_LOINC_ASSIGN_ID, 
//		        LOINC_NUM, 
//		        TEST_CODE_ID, 
//		        SHORT_DESCRIPTION, 
//		        DESCRIPTION AS NOTES, 
//		        PRICE,
//		        DOCTOR_PARTY_ID
//		    FROM 
//		        HEALTH_CARE_LOINC_ASSIGN
//		    WHERE 
//		        DOCTOR_PARTY_ID IN :doctorId
//		        AND (
//		            LOWER(LOINC_NUM) LIKE LOWER(CONCAT('%', :search, '%')) 
//		            OR LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
//		            OR LOWER(DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) 
//                    OR LOWER(TEST_CODE_ID) LIKE LOWER(CONCAT('%', :search, '%'))  
//		        )
//		     ORDER BY 
//			  	HEALTH_CARE_LOINC_ASSIGN_ID DESC 
//		    """, nativeQuery = true)
//		List<Object[]> getFavoriteLabs(@Param("doctorId") List<String>doctorId, @Param("search") String search);
		
		@Query(value = """
		    SELECT 
		        l.HEALTH_CARE_LOINC_ASSIGN_ID, 
		        l.LOINC_NUM, 
		        l.TEST_CODE_ID, 
		        CASE 
		            WHEN l.SHORT_DESCRIPTION IS NOT NULL AND l.SHORT_DESCRIPTION != '' 
		            THEN l.SHORT_DESCRIPTION 
		            ELSE lo.LONG_COMMON_NAME 
		        END AS SHORT_DESCRIPTION,
		        l.DESCRIPTION AS NOTES,
		        l.PRICE,
		        l.DOCTOR_PARTY_ID
		    FROM 
		        HEALTH_CARE_LOINC_ASSIGN l
		    LEFT JOIN LOINC lo ON l.LOINC_NUM = lo.LOINC_NUM
		    WHERE 
		        l.DOCTOR_PARTY_ID IN (:doctorId)
		        AND (
		            LOWER(l.LOINC_NUM) LIKE LOWER(CONCAT('%', :search, '%')) 
		            OR LOWER(l.TEST_CODE_ID) LIKE LOWER(CONCAT('%', :search, '%'))
		            OR LOWER(l.DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) 
		            OR LOWER(
		                CASE 
		                    WHEN l.SHORT_DESCRIPTION IS NOT NULL AND l.SHORT_DESCRIPTION != '' 
		                    THEN l.SHORT_DESCRIPTION 
		                    ELSE lo.LONG_COMMON_NAME 
		                END
		            ) LIKE LOWER(CONCAT('%', :search, '%'))
		        )
		    ORDER BY 
		        l.HEALTH_CARE_LOINC_ASSIGN_ID DESC
		""", nativeQuery = true)
		List<Object[]> getFavoriteLabs(
		    @Param("doctorId") List<String> doctorId,
		    @Param("search") String search
		);
		
		@Query(value = """
	              SELECT
	                  l.HEALTH_CARE_LOINC_ASSIGN_ID,
	                  l.LOINC_NUM,
	                  l.TEST_CODE_ID,
	                  CASE
	                      WHEN l.SHORT_DESCRIPTION IS NOT NULL AND l.SHORT_DESCRIPTION != ''
	                      THEN l.SHORT_DESCRIPTION
	                      ELSE lo.LONG_COMMON_NAME
	                  END AS SHORT_DESCRIPTION,
	                  l.DESCRIPTION AS NOTES,
	                  l.PRICE,
	                  l.DOCTOR_PARTY_ID
	              FROM
	                  HEALTH_CARE_LOINC_ASSIGN l
	              LEFT JOIN LOINC lo ON l.LOINC_NUM = lo.LOINC_NUM
	              WHERE
	                  l.DOCTOR_PARTY_ID IN (:doctorId)
	                  AND (:labels IS NULL OR :labels = '' OR EXISTS (
	                      SELECT 1 FROM MODULE_LABEL ml
	                      WHERE ml.MODULE_ASSIGN_ID = l.HEALTH_CARE_LOINC_ASSIGN_ID
	                      AND ml.MODULE = 'TEST_ORDER'
	                      AND ml.LABEL_ID IN (:labels)
	                  ))
	              ORDER BY
	                  l.HEALTH_CARE_LOINC_ASSIGN_ID DESC
	          """, nativeQuery = true)
	          List<Object[]> getLabelFavoriteLabs(
	              @Param("doctorId") List<String> doctorId,
	              @Param("labels") String labels
	          );

		
		// With Pagination
		
		@Query("""
			    SELECT h
			    FROM HealthCareLoincAssign h
			    WHERE h.doctorPartyId IN (:doctorPartyIds)
			      AND (
			          :search IS NULL OR :search = '' OR
			          LOWER(h.loincNum) LIKE LOWER(CONCAT('%', :search, '%')) OR
			          LOWER(h.shortDescription) LIKE LOWER(CONCAT('%', :search, '%')) OR
			          LOWER(h.description) LIKE LOWER(CONCAT('%', :search, '%')) OR
			          LOWER(h.testCodeId) LIKE LOWER(CONCAT('%', :search, '%'))
			      )
			    ORDER BY h.lastUpdatedStamp DESC
			""")
			Page<HealthCareLoincAssign> getFavoriteLabsWithPagination(
			    @Param("doctorPartyIds") List<String> doctorPartyIds,
			    @Param("search") String search,
			    Pageable pageable
			);



}