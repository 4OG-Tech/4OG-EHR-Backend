package com.health.medicalrecord.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.health.medicalrecord.dto.ListFavouriteProcedureDTO;
import com.health.model.entity.HealthCareProcedureAssign;

public interface HealthCareProcedureAssignRepository extends JpaRepository<HealthCareProcedureAssign, String>{

	@Query(value = """
	    SELECT
	        hcpa.HEALTH_CARE_PROCEDURE_ASSIGN_ID AS procedureAssignId,
	        hcpa.ICD10_PCS_ID AS icd,
	        hcpa.CPT_ID AS cpt,
	        hcpa.HCPCS_ID AS hcpcs,
	        hcpa.SNOMED_CT AS snomed,
	        hcpa.PROCEDURE_CODE_ID AS procedureCodeId,
	        hcpa.PROCEDURE_CODE AS procedureCode,
	        hcpa.DESCRIPTION AS procedureNotes,
	        hcpa.SHORT_DESCRIPTION AS shortDescription,
	        hcpa.PRICE AS price,
	        hcpa.DOCTOR_PARTY_ID AS doctorPartyId
	    FROM HEALTH_CARE_PROCEDURE_ASSIGN hcpa
	    WHERE hcpa.DOCTOR_PARTY_ID IN (:partyIds)  AND (
	        LOWER(hcpa.SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
	        LOWER(hcpa.ICD10_PCS_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
	        LOWER(hcpa.CPT_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
	        LOWER(hcpa.HCPCS_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
	        LOWER(hcpa.SNOMED_CT) LIKE LOWER(CONCAT('%', :search, '%')) OR
	        LOWER(hcpa.PROCEDURE_CODE) LIKE LOWER(CONCAT('%', :search, '%')) OR
	        LOWER(CAST(hcpa.DESCRIPTION AS CHAR)) LIKE LOWER(CONCAT('%', :search, '%')) OR
	        hcpa.PRICE LIKE CONCAT('%', :search, '%')
	    )
	    ORDER BY hcpa.HEALTH_CARE_PROCEDURE_ASSIGN_ID DESC
	""", nativeQuery = true)
	List<ListFavouriteProcedureDTO> findAllFavouriteProcedureByPartyId(
	    @Param("partyIds") List<String> partyIds,
	    @Param("search") String search
	);
	
	@Query(value = """
		    SELECT
		        hcpa.HEALTH_CARE_PROCEDURE_ASSIGN_ID AS procedureAssignId,
		        hcpa.ICD10_PCS_ID AS icd,
		        hcpa.CPT_ID AS cpt,
		        hcpa.HCPCS_ID AS hcpcs,
		        hcpa.SNOMED_CT AS snomed,
		        hcpa.PROCEDURE_CODE_ID AS procedureCodeId,
		        hcpa.PROCEDURE_CODE AS procedureCode,
		        hcpa.DESCRIPTION AS procedureNotes,
		        hcpa.SHORT_DESCRIPTION AS shortDescription,
		        hcpa.PRICE AS price,
		        hcpa.DOCTOR_PARTY_ID AS doctorPartyId
		    FROM HEALTH_CARE_PROCEDURE_ASSIGN hcpa
		    WHERE hcpa.DOCTOR_PARTY_ID IN (:partyIds) 
		     AND (:labels IS NULL OR :labels = '' OR EXISTS (
			            SELECT 1 FROM MODULE_LABEL ml 
			            WHERE ml.MODULE_ASSIGN_ID = hcpa.HEALTH_CARE_PROCEDURE_ASSIGN_ID 
			            AND ml.MODULE = 'PROCEDURE' 
			            AND ml.LABEL_ID IN (:labels)
			        ))
		    ORDER BY hcpa.HEALTH_CARE_PROCEDURE_ASSIGN_ID DESC
		""", nativeQuery = true)
		List<ListFavouriteProcedureDTO> findAllFavouriteProcedureLabelsByPartyId(
		    @Param("partyIds") List<String> partyIds,
		    @Param("labels") String labels
		);

	
	@Query("""
		    SELECT COUNT(p) > 0 FROM HealthCareProcedureAssign p 
		    WHERE p.doctorId = :doctorId 
		      AND (:excludeId IS NULL OR p.healthCareProcedureAssignId <> :excludeId)
		      AND (
		          (:icd10PcsId IS NOT NULL AND :icd10PcsId <> '' AND p.icd10PcsId = :icd10PcsId) OR
		          (:cptId IS NOT NULL AND :cptId <> '' AND p.cptId = :cptId) OR
		          (:hcpcsId IS NOT NULL AND :hcpcsId <> '' AND p.hcpcsId = :hcpcsId) OR
		          (:snomedCt IS NOT NULL AND :snomedCt <> '' AND p.snomedCt = :snomedCt) OR
		          (:procedureCodeId IS NOT NULL AND :procedureCodeId <> '' AND p.procedureCodeId = :procedureCodeId) OR
		          (:shortDescription IS NOT NULL AND :shortDescription <> '' AND p.shortDescription = :shortDescription)
		      )
		""")
		boolean existsDuplicateProcedure(
		    @Param("doctorId") String doctorId,
		    @Param("excludeId") String excludeId,
		    @Param("icd10PcsId") String icd10PcsId,
		    @Param("cptId") String cptId,
		    @Param("hcpcsId") String hcpcsId,
		    @Param("snomedCt") String snomedCt,
		    @Param("procedureCodeId") String procedureCodeId,
		    @Param("shortDescription") String shortDescription
		);

	
	//freetext
	@Query("""
		    SELECT COUNT(p) > 0 FROM HealthCareProcedureAssign p 
		    WHERE p.doctorId = :doctorId
		      AND (:excludeId IS NULL OR p.healthCareProcedureAssignId <> :excludeId)
		      AND (p.icd10PcsId IS NULL OR TRIM(p.icd10PcsId) = '')
		      AND (p.cptId IS NULL OR TRIM(p.cptId) = '')
		      AND (p.hcpcsId IS NULL OR TRIM(p.hcpcsId) = '')
		      AND (p.snomedCt IS NULL OR TRIM(p.snomedCt) = '')
		      AND (p.procedureCodeId IS NULL OR TRIM(p.procedureCodeId) = '')
		      AND (p.shortDescription = :shortDescription)
		""")
		boolean existsCustomProcedureDescriptionOnly(
		    @Param("doctorId") String doctorId,
		    @Param("excludeId") String excludeId,
		    @Param("shortDescription") String shortDescription
		);

	


}
