package com.health.medicalrecord.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareLaboratory;

@Repository
public interface HealthCareLaboratoryRepository extends JpaRepository<HealthCareLaboratory, String> {
	
	boolean existsByHealthCareLabTestOrderId(String healthCareLabTestOrderId);
	
	//List<HealthCareLaboratory> findByHealthCareVisitId(String visitId);
	
	@Query("""
		    SELECT l
		    FROM HealthCareLaboratory l
		    WHERE l.healthCareVisit.healthCareVisitId = :visitId
		      AND l.testOrder IS NULL
		""")
		List<HealthCareLaboratory> findByHealthCareVisitId(@Param("visitId") String visitId);
	
	
	@Query(value = """
			SELECT L.LONG_COMMON_NAME FROM LOINC L WHERE LOINC_NUM = :loincCode 
		""", nativeQuery = true)
	String findByLOINCCode(@Param("loincCode") String loincCode);

	
	@Query("SELECT h.healthCareVisitId FROM HealthCareLaboratory h WHERE h.healthCareLaboratoryId = :labId")
	Optional<String> findVisitIdByLabId(@Param("labId") String labId);

   @Query(value = """
		    SELECT 
		        LOINC_NUM,
		        TEST_CODE,
		        SHORT_DESCRIPTION,
		        PRICE,
		        DESCRIPTION,
		        HEALTH_CARE_LABORATORY_ID,
		        FROM_DATE
		    FROM 
		        HEALTH_CARE_LABORATORY
		    WHERE 
		        PARTY_ID = :partyId
		        AND TEST_ORDER IS NULL
		        AND (
		            LOWER(LOINC_NUM) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(TEST_CODE) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
		        )
		        AND ((:visitId IS NULL OR :visitId = '') OR HEALTH_CARE_VISIT_ID < :visitId)
		    ORDER BY 
		        FROM_DATE DESC
		    """,
		    countQuery = """
		    SELECT COUNT(*) FROM HEALTH_CARE_LABORATORY
		    WHERE 
		        PARTY_ID = :partyId
		        AND TEST_ORDER IS NULL
		        AND (
		            LOWER(LOINC_NUM) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(TEST_CODE) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
		        )
		        AND ((:visitId IS NULL OR :visitId = '') OR HEALTH_CARE_VISIT_ID < :visitId)
		    """,
		    nativeQuery = true)
		Page<Object[]> getPastLabOrders(
		    @Param("partyId") String partyId,
		    @Param("visitId") String visitId,
		    @Param("search") String search,
		    Pageable pageable
			);
		
	    boolean existsByHealthCareVisitId(String visitId);
	    
	    @Query("SELECT h.healthCareVisitId, h.partyId FROM HealthCareLaboratory h WHERE h.healthCareLaboratoryId = :labId")
	    List<Object[]> findVisitIdAndPartyIdByLabId(@Param("labId") String labId);
	    
        
        @Transactional
        @Modifying
        @Query("DELETE FROM HealthCareLaboratory h WHERE h.healthCareVisitId = :visitId")
        void deleteByVisitId(@Param("visitId") String visitId);
	    

//Lab List for Admin and lab User        
        @Query(value = """
        	    SELECT 
        	        H.HEALTH_CARE_LAB_TEST_ORDER_ID,  
        	        DATE_FORMAT(H.FROM_DATE, '%Y-%m-%d'),
        	        PG.GROUP_NAME,
        	        d.FIRST_NAME AS DOCTOR_FIRST_NAME,
        	        d.LAST_NAME AS DOCTOR_LAST_NAME,
        	        d.PERSONAL_TITLE AS DOCTOR_TITLE,
        	        P.FIRST_NAME AS PATIENT_FIRST_NAME,
        	        P.LAST_NAME AS PATIENT_LAST_NAME,
        	        P.PERSONAL_TITLE AS PATIENT_TITLE,
        	        H.HEALTH_CARE_VISIT_ID,
        	        H.LOINC_NUM,
        	        H.SHORT_DESCRIPTION,
        	        H.STATUS,
        	        H.HEALTH_CARE_LABORATORY_ID,
        	        DATE_FORMAT(H.THRU_DATE, '%Y-%m-%d') AS THRU_DATE,
        	        H.ASSIGNE_ID,
        	        AUL.AUXILIARY_USER_NAME AS LAB_NAME,
        	        H.TEST_CODE
        	    FROM HEALTH_CARE_LABORATORY H
        	    JOIN PERSON P ON P.PARTY_ID = H.PARTY_ID
        	    LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = H.PARTY_ID
        	    LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = PR.PARTY_ID_FROM
        	    LEFT JOIN PERSON d ON d.PARTY_ID = PR.PARTY_ID_FROM
        	    LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.USER_LOGIN_ID = H.ASSIGNE_ID
        	    WHERE H.ASSIGNE_ID IN (:labTechIds)
        	      AND (:fromDate IS NULL OR DATE(H.FROM_DATE) >= DATE(:fromDate))
        	      AND (:toDate IS NULL OR DATE(H.FROM_DATE) < DATE(:toDate))
        	      AND (:status IS NULL OR LOWER(H.STATUS) LIKE LOWER(:status))
        	      AND (:search IS NULL OR (
        		       LOWER(H.HEALTH_CARE_LAB_TEST_ORDER_ID) LIKE :search
        		       OR LOWER(CONCAT_WS(' ', P.PERSONAL_TITLE, P.FIRST_NAME, P.LAST_NAME)) LIKE :search
                       OR LOWER(CONCAT_WS(' ', d.PERSONAL_TITLE, d.FIRST_NAME, d.LAST_NAME)) LIKE :search
                       OR LOWER(PG.GROUP_NAME) LIKE :search
                       OR REPLACE(LOWER(AUL.AUXILIARY_USER_NAME), ' ', '') LIKE REPLACE(:search, ' ', '')
                       ))
        	    ORDER BY H.FROM_DATE DESC
        	    """,
        	    countQuery = """
        	    SELECT COUNT(*)
        	    FROM HEALTH_CARE_LABORATORY H
        	    JOIN PERSON P ON P.PARTY_ID = H.PARTY_ID
        	    LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = H.PARTY_ID
        	    LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = PR.PARTY_ID_FROM
        	    LEFT JOIN PERSON d ON d.PARTY_ID = PR.PARTY_ID_FROM
          	    LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.USER_LOGIN_ID = H.ASSIGNE_ID
        	    WHERE H.ASSIGNE_ID IN (:labTechIds)
        	      AND (:fromDate IS NULL OR DATE(H.FROM_DATE) >= DATE(:fromDate))
        	      AND (:toDate IS NULL OR DATE(H.FROM_DATE) < DATE(:toDate))
        	      AND (:status IS NULL OR LOWER(H.STATUS) LIKE LOWER(:status))
        	      AND (:search IS NULL OR (
        		       LOWER(H.HEALTH_CARE_LAB_TEST_ORDER_ID) LIKE :search
        		       OR LOWER(CONCAT_WS(' ', P.PERSONAL_TITLE, P.FIRST_NAME, P.LAST_NAME)) LIKE :search
                       OR LOWER(CONCAT_WS(' ', d.PERSONAL_TITLE, d.FIRST_NAME, d.LAST_NAME)) LIKE :search
                       OR LOWER(PG.GROUP_NAME) LIKE :search
                       OR REPLACE(LOWER(AUL.AUXILIARY_USER_NAME), ' ', '') LIKE REPLACE(:search, ' ', '')
                       ))
        	    """,
        	    nativeQuery = true)
        	Page<Object[]> findLabOrdersForAdminAndLabTechnician(
        		@Param("status") String status,
        		@Param("labTechIds") List<String> labTechIds,      	 
        	    @Param("search") String search,
        	    @Param("fromDate") LocalDate fromDate,
        	    @Param("toDate") LocalDate toDate,
        	    Pageable pageable
        	);
        	
        	
        	 
        	    @Query("SELECT h.healthCareLaboratoryId FROM HealthCareLaboratory h WHERE h.healthCareVisitId = :visitId AND h.status = 'New'")
        	    List<String> findLaboratoryIdsByVisitIdAndStatusNew(@Param("visitId") String visitId);

        	    List<HealthCareLaboratory> findByHealthCareLaboratoryIdIn(List<String> ids);

				@Query("SELECT h.healthCareLaboratoryId FROM HealthCareLaboratory h WHERE h.healthCareVisitId = :visitId")
				List<String> findLaboratoryIdsByHealthCareVisitId(@Param("visitId") String visitId);
				
				@Query(value = """
				        SELECT HCL.ASSIGNE_ID
				        FROM HEALTH_CARE_LABORATORY HCL
				        JOIN AUXILIARY_USER_LOGIN AUL ON AUL.USER_LOGIN_ID = HCL.ASSIGNE_ID
				        JOIN PARTY_RELATIONSHIP PR ON AUL.PARTY_ID = PR.PARTY_ID_TO
				        WHERE PR.PARTY_ID_FROM = :partyIdFrom
				          AND HCL.STATUS = 'Sent'
				        """, nativeQuery = true)
			   List<String> findAssigneeIdsByPartyIdFrom(@Param("partyIdFrom") String partyIdFrom);

			   List<HealthCareLaboratory> findByHealthCareLabTestOrderId(String testOrderId);

			   @Query("SELECT h FROM HealthCareLaboratory h WHERE h.healthCareLaboratoryId = :labId")
				    Optional<HealthCareLaboratory> findStatusByLabId(@Param("labId") String labId);
			   
			    @Query("SELECT h.healthCareLaboratoryId, h.status FROM HealthCareLaboratory h WHERE h.healthCareLaboratoryId IN :labIds")
			    List<Object[]> findStatusesByLabIds(@Param("labIds") List<String> labIds);
			    
			    @Query("SELECT pl.id.label FROM PartyLabel pl JOIN ModuleLabel ml ON pl.id.labelId = ml.id.labelId WHERE ml.id.moduleAssignId = :partyId AND ml.id.module = 'TEST_ORDER'")
				List<String> findLabelsByModuleAssignId(@Param("partyId") String partyId);
			    
			    @Query("SELECT pl.id.label FROM PartyLabel pl JOIN ModuleLabel ml ON pl.id.labelId = ml.id.labelId WHERE pl.id.partyId = :partyId AND ml.id.module = :module")
				List<String> findLabelsByPartyId(@Param("partyId") String partyId, @Param("module") String module);
	
	@Query("SELECT h FROM HealthCareLaboratory h JOIN HealthCareLabTestOrder hcl ON h.healthCareLabTestOrderId = hcl.healthCareLabTestOrderId WHERE h.healthCareVisitId = :visitId")
	List<HealthCareLaboratory> findLabsByHealthCareVisitId(@Param("visitId") String visitId);
	
	@Query("SELECT h FROM HealthCareLaboratory h WHERE h.healthCareVisitId = :visitId AND h.testOrder IS NOT NULL")
	List<HealthCareLaboratory> findAllByHealthCareVisitId(@Param("visitId") String visitId);
}