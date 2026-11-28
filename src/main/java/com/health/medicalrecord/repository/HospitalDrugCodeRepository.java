package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HospitalDrugCode;

@Repository
public interface HospitalDrugCodeRepository extends JpaRepository<HospitalDrugCode, String> {
	
	@Query("""
		    SELECT 
		        hdc.drugCodeId, 
		        hdc.drugCode, 
		        p.productId, 
		        hdc.hospital.partyId, 
		        p.description, 
		        hdc.strength,
		        p.fixedAmount,
		        hdc.company
		    FROM HospitalDrugCode hdc
		    JOIN hdc.product p
		    WHERE hdc.hospital.partyId = :hospitalPartyId
		      AND (  LOWER(hdc.drugCode) LIKE CONCAT('%', LOWER(:search), '%'))
		    ORDER BY hdc.drugCodeId DESC
		""")
		Page<Object[]> searchByMedicationCode(@Param("hospitalPartyId") String hospitalPartyId,
		                                                          @Param("search") String search,
		                                                          Pageable pageable);

		@Query("SELECT h.drugCodeId, h.product.productId FROM HospitalDrugCode h WHERE h.drugCodeId IN :ids")
		List<Object[]> findDrugCodeAndProductIdByIds(@Param("ids") List<String> ids);

		boolean existsByDrugCodeAndHospitalPartyId(String medicationCode, String hospitalPartyId);

		boolean existsByDrugCodeAndHospitalPartyIdAndDrugCodeIdNot(String medicationCode, String hospitalPartyId,
				String medicationCodeId);

}
	