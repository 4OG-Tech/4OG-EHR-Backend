package com.health.common.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.HospitalProcedureCode;

@Repository
public interface HospitalProcedureCodeRepository extends JpaRepository<HospitalProcedureCode, String> {
	
	@Query(value = """
		    SELECT 
		        'PROCEDURE_CODE' AS codeType, 
		        PROCEDURE_CODE_ID AS codeId, 
		        SHORT_DESCRIPTION AS description, 
		        PROCEDURE_CODE AS procedureCode, 
		        PRICE AS price
		    FROM HOSPITAL_PROCEDURE_CODE 
		    WHERE HOSPITAL_PARTY_ID = :partyId 
		      AND (
		            (:isEHR = true AND (
		                UPPER(SHORT_DESCRIPTION) LIKE CONCAT('%', UPPER(:search), '%') OR 
		                UPPER(PROCEDURE_CODE) LIKE CONCAT('%', UPPER(:search), '%')
		            )) 
		            OR (:isEHR = false AND UPPER(PROCEDURE_CODE) LIKE CONCAT('%', UPPER(:search), '%'))
		      )
		   ORDER BY PROCEDURE_CODE_ID DESC
		""", nativeQuery = true)
		List<MedicalCodeDTO> searchCustomProcedureCode(
		    @Param("search") String search, 
		    @Param("partyId") String partyId, 
		    @Param("isEHR") boolean isEHR,
		    Pageable pageable
		);
	
	@Query("""
		    SELECT h.id, h.procedureCode, h.hospitalPartyId, h.shortDescription, h.price
		    FROM HospitalProcedureCode h
		    WHERE h.hospital.partyId = :hospitalPartyId
		    AND (LOWER(h.procedureCode) LIKE LOWER(CONCAT('%', :search, '%')))
		    ORDER BY h.id desc
		""")
		Page<Object[]> searchByProcedureCodeOrDescription(@Param("hospitalPartyId") String hospitalPartyId,
		                                                         @Param("search") String search,
		                                                         Pageable pageable);

	boolean existsByProcedureCodeAndHospitalPartyId(String procedureCode, String hospitalPartyId);

	boolean existsByProcedureCodeAndHospitalPartyIdAndIdNot(String procedureCode, String hospitalPartyId,
			String procedureCodeId);

}