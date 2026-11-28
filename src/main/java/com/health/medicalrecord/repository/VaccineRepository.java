package com.health.medicalrecord.repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.HealthCareVaccine;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface VaccineRepository extends Repository<HealthCareVaccine, String> {

	@Query(value = """
		    SELECT 
		        CVX_CODE AS codeId,
		        SHORT_DESCRIPTION AS description,
		        'vaccine' AS codeType,
		        FULL_VACCINE_NAME AS vaccineFullName
		    FROM CVX 
		    WHERE 
		         (MATCH (CVX_CODE,SHORT_DESCRIPTION) AGAINST (:fullText IN BOOLEAN MODE)
                   OR UPPER(CVX_CODE) LIKE UPPER(CONCAT( :search, '%')))
		    ORDER BY STATUS
		""", nativeQuery = true)
		List<MedicalCodeDTO> getVaccineCodes(@Param("fullText") String fullText,@Param("search") String search);

}
