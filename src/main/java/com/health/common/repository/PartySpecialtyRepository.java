package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PartySpecialty;
import com.health.model.entity.PartySpecialtyIdCK;
import com.health.users.dto.ListSpecialtyDTO;

@Repository
public interface PartySpecialtyRepository extends JpaRepository<PartySpecialty, PartySpecialtyIdCK> {

	@Query("SELECT COUNT(ps) > 0 FROM PartySpecialty ps JOIN ps.specialty s " +
	           "WHERE s.specialtyTypeId = 'HEALTH-CARE' AND ps.id.partyId = :partyId " +
	           "AND ps.id.specialtyId = :specialtyId")
	    boolean existsByPartyIdAndSpecialtyId(@Param("partyId") String partyId, 
	                                          @Param("specialtyId") String specialtyId);
	
	
	@Query("SELECT ps.id.specialtyId FROM PartySpecialty ps WHERE ps.id.partyId = :partyId")
	List<String> findSpecialtyIdsByPartyId(@Param("partyId") String partyId);

	void deleteByIdPartyId(String partyId);
	
	@Query("SELECT s.specialtyId AS specialtyId, s.specialtyName AS specialtyName FROM Specialty s WHERE s.specialtyTypeId = 'HEALTH-CARE' ORDER BY s.specialtyName")
	List<ListSpecialtyDTO> findAllSpecialty();
	
	@Query("SELECT s.specialtyName " +
	           "FROM PartySpecialty ps " +
	           "JOIN ps.specialty s " +
	           "WHERE s.specialtyTypeId = 'HEALTH-CARE' " +
	           "AND ps.id.partyId = :partyId")
	List<String> findSpecialtyNamesByPartyIdAndHealthcareType(@Param("partyId") String partyId);
	
	
	@Query(
		    value = """
		        SELECT S.SPECIALTY_NAME  
		        FROM PARTY_SPECIALTY PS 
		        JOIN SPECIALTY S ON S.SPECIALTY_ID = PS.SPECIALTY_ID 
		        WHERE PS.PARTY_ID = :partyId
		        UNION
		        SELECT PCS.SPECIALTY_NAME 
		        FROM PARTY_CUSTOM_SPECIALTY PCS 
		        WHERE PCS.PARTY_ID = :partyId
		    """,
		    nativeQuery = true
		)
		List<String> findSpecialtiesByPartyId(@Param("partyId") String partyId);



}
