package com.health.common.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HospitalTestCode;

@Repository
public interface HospitalTestCodeRepository extends JpaRepository<HospitalTestCode, String> {

	@Query("""
			    SELECT HTC.testCodeId, HTC.testCode, P.productId, HTC.hospitalCodeId, P.description, P.fixedAmount,
			    HTC.result,HTC.resultUnit,HTC.referenceRange 
			    FROM HospitalTestCode HTC
			    LEFT JOIN HTC.product P
			    WHERE HTC.hospitalCodeId = :hospitalPartyId
			   AND (
		         	LOWER(HTC.testCode) LIKE LOWER(CONCAT('%', :search, '%'))
			   	)
			    ORDER BY HTC.testCodeId desc
			""")
	Page<Object[]> searchByLabOrderCode(@Param("hospitalPartyId") String hospitalPartyId,
                                    @Param("search") String search,
                                    Pageable pageable);
	
	@Query("""
		    SELECT HTC.testCodeId, P.productId
		    FROM HospitalTestCode HTC
		    LEFT JOIN HTC.product P
		    WHERE HTC.testCodeId IN :ids
		""")
		List<Object[]> findTestCodeAndProductIdByIds(@Param("ids") List<String> ids);

	boolean existsByTestCodeAndHospitalCodeId(String labOrderCode, String hospitalPartyId);

	boolean existsByTestCodeAndHospitalCodeIdAndTestCodeIdNot(String labOrderCode, String hospitalPartyId,
			String labOrderCodeId);	
}
	