package com.health.settings.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HospitalTax;
import com.health.settings.dto.HospitalTaxListDTO;

@Repository
public interface HospitalTaxRepository extends JpaRepository<HospitalTax, String> {
	
	@Query("""
		    SELECT new com.health.settings.dto.HospitalTaxListDTO(
		        ht.taxCodeId,
		        p.fixedAmount,
		        p.description,
		        ht.setAsDefault
		    )
		    FROM HospitalTax ht
		    JOIN ht.product p
		    WHERE ht.hospitalPartyId = :hospitalPartyId
		      AND (:searchString IS NULL OR LOWER(p.description) LIKE LOWER(CONCAT('%', :searchString, '%')))
		          ORDER BY ht.taxCodeId DESC
		    """)
	Page<HospitalTaxListDTO> findByHospitalPartyIdWithSearch(
	        @Param("hospitalPartyId") String hospitalPartyId,
	        @Param("searchString")   String search,
	        Pageable pageable
		);

	List<HospitalTax> findByTaxCodeIdIn(List<Long> taxCodeIds);
	void deleteByTaxCodeIdIn(List<String> existingTaxCodeIds);
}