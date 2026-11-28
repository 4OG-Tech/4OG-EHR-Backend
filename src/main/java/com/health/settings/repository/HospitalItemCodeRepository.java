package com.health.settings.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HospitalItemCode;

@Repository
public interface HospitalItemCodeRepository extends JpaRepository<HospitalItemCode,String> {

	boolean existsById(String itemCodeId);
	@Query("""
		    SELECT h.itemCodeId, h.itemCode, h.productID, h.hospitalPartyId, p.description, p.fixedAmount
		    FROM HospitalItemCode h
		    JOIN Product p ON h.productID = p.productId
		    WHERE h.hospitalPartyId = :hospitalPartyId
		    AND (
		        :searchString IS NULL OR
		        LOWER(h.itemCode) LIKE LOWER(CONCAT('%', :searchString, '%'))
			    )
		    ORDER BY h.itemCodeId desc
		""")
		Page<Object[]> searchByItemCode(
		    @Param("hospitalPartyId") String hospitalPartyId,
		    @Param("searchString") String searchString,
		    Pageable pageable
		);
		
		@Query("""
			    SELECT h.itemCodeId, h.productID, h.hospitalPartyId
			    FROM HospitalItemCode h
			    WHERE h.itemCodeId IN :ids
			""")
		List<Object[]> findItemCodeAndProductIdByIds(@Param("ids") List<String> ids);
		
		boolean existsByItemCodeAndHospitalPartyIdAndItemCodeIdNot(String itemCode, String hospitalPartyId,
				String itemCodeId);
		boolean existsByItemCodeAndHospitalPartyId(String itemCode, String hospitalPartyId);

}