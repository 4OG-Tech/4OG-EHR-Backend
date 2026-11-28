package com.health.common.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.PartyRole;
import com.health.model.entity.PartyRoleIdCK;

import jakarta.transaction.Transactional;

@Repository
public interface PartyRoleRepository extends JpaRepository<PartyRole, PartyRoleIdCK> {
	List<PartyRole> findByPartyId(String partyId);

	Optional<PartyRole> findByPartyIdAndRoleTypeId(String partyId, String string);
	
	@Query("SELECT p FROM PartyRole p WHERE p.id.roleTypeId = :roleTypeId")
	Optional<PartyRole> findByPartyRoleTypeId(@Param("roleTypeId") String roleTypeId);
	
	@Query("SELECT pr.roleTypeId FROM PartyRole pr WHERE pr.partyId = :partyId")
    String findRoleTypeIdsByPartyId(@Param("partyId") String partyId);
	
	@Query("SELECT p FROM PartyRole p WHERE p.party.id = :partyId")
	Optional<PartyRole> findByIdPartyId(@Param("partyId") String partyId);
	
	@Query(value = """
			  SELECT PR.ROLE_TYPE_ID
			  FROM PARTY_ROLE PR
			  WHERE PR.PARTY_ID = :partyId
			  ORDER BY 
			    CASE 
			      WHEN PR.ROLE_TYPE_ID = 'HOSPITAL' THEN 1
			      ELSE 2
			    END
			  LIMIT 1
			""", nativeQuery = true)
			String findRoleByPartyId(@Param("partyId") String partyId);
		
	@Query(value = """
			  SELECT role_name FROM (
			    SELECT 
			      CASE 
			        WHEN UR.ROLE_NAME IS NOT NULL THEN
			          CASE UR.ROLE_NAME
			            WHEN 'Admin' THEN 'HOSPITAL-ADMIN'
			            WHEN 'Front-Office-User' THEN 'FRONT-OFFICE-USER'
			            WHEN 'Lab Technician' THEN 'LAB-USER'
			            WHEN 'Pharmacist' THEN 'PHARMACY-USER'
			            WHEN 'Doctor' THEN 'DOCTOR'
			            ELSE 'HOSPITAL-USER'
			          END
			        ELSE PR.ROLE_TYPE_ID
			      END AS role_name,
			      CASE 
			        WHEN PR.ROLE_TYPE_ID = 'HOSPITAL' THEN 1
			        ELSE 2
			      END AS priority
			    FROM PARTY_ROLE PR
			    LEFT JOIN USER_ROLE UR ON PR.PARTY_ID = UR.USER_PARTY_ID
			    WHERE PR.PARTY_ID = :partyId
			  ) AS ranked_roles
			  ORDER BY priority
			  LIMIT 1
			  """, nativeQuery = true)
			String findRoleByPartyIdAdjustedRole(@Param("partyId") String partyId);
	
	
	@Modifying
    @Transactional
    @Query(value = "DELETE FROM PARTY_ROLE WHERE PARTY_ID = :partyId AND ROLE_TYPE_ID = :roleTypeId", nativeQuery = true)
    void deleteByPartyIdNative(@Param("partyId") String partyId,@Param("roleTypeId") String roleTypeId);



}
