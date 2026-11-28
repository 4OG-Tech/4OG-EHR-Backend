package com.health.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PartyRelationshipIdCK;
import com.health.users.dto.PartyRelationshipProjection;

@Repository
public interface PartyRelationshipRepository  extends JpaRepository<PartyRelationship, PartyRelationshipIdCK> {

		@Query("""
			    SELECT 
			        pr.partyIdFrom AS partyIdFrom,
			        pr.partyIdTo AS partyIdTo,
			        pr.roleTypeIdFrom AS roleTypeIdFrom,
			        pr.roleTypeIdTo AS roleTypeIdTo,
			        pr.fromDate AS fromDate,
			        pr.status.statusId AS statusId
			    FROM PartyRelationship pr
			    WHERE pr.partyIdTo = :partyIdTo
			    """)
		
		List<PartyRelationshipProjection> findByPartyIdTo(@Param("partyIdTo") String partyIdTo);

		
		@Query("SELECT pr.partyIdFrom FROM PartyRelationship pr WHERE pr.partyIdTo = :partyIdTo")
		String findParentIdByPartyId(@Param("partyIdTo") String partyId);
		
		@Transactional
		@Modifying
	    @Query("DELETE FROM PartyRelationship pr WHERE pr.partyIdTo IN :patientIds")
	    void deleteByPartyIdToIn(@Param("patientIds") List<String> patientIds);
		
		@Query("SELECT COUNT(pr) > 0 FROM PartyRelationship pr WHERE pr.partyIdTo = :partyId AND pr.partyIdFrom = :partyId")
		boolean existsByPartyId(@Param("partyId") String partyId);
		
		@Query("SELECT pr.partyIdFrom FROM PartyRelationship pr WHERE pr.partyIdTo = :partyId")
	    String findPartyIdFromByPartyId(@Param("partyId") String partyId);
		
		@Query("SELECT pr.roleTypeIdTo FROM PartyRelationship pr WHERE pr.partyIdTo = :partyId")
	    String findRoleByPartyId(@Param("partyId") String partyId);
		
		@Query("SELECT pr.partyIdTo FROM PartyRelationship pr WHERE pr.partyIdFrom = :partyId AND pr.roleTypeIdTo != :roleType")
		List<String> findPartyIdToByPartyIdAndRoleTypeNot(@Param("partyId") String partyId, @Param("roleType") String roleType);
		
		 @Query(value = """
	        SELECT PR.PARTY_ID_FROM 
	        FROM USER_LOGIN UL 
	        JOIN PARTY_RELATIONSHIP PR ON UL.PARTY_ID = PR.PARTY_ID_TO 
	        WHERE UL.USER_LOGIN_ID = :userLoginId
	    """, nativeQuery = true)
	    String findPartyIdFromByUserLoginId(@Param("userLoginId") String userLoginId);
		 
		 @Query("SELECT pr.partyIdTo FROM PartyRelationship pr WHERE pr.partyIdFrom = :partyId  AND pr.roleTypeIdTo != 'PATIENT'")
		 List<String> findByPartyIdFrom(@Param("partyId") String partyId);


		 @Query("SELECT pr.partyIdTo FROM PartyRelationship pr WHERE pr.partyIdFrom = :partyIdFrom AND pr.roleTypeIdTo = :roleTypeIdTo")
		    List<String> findPartyIdsByPartyIdFromAndRoleTypeIdTo(@Param("partyIdFrom") String partyIdFrom, 
		                                                           @Param("roleTypeIdTo") String roleTypeIdTo);
		 
		 @Query("SELECT pr.partyIdTo FROM PartyRelationship pr WHERE pr.partyIdFrom = :partyIdFrom AND pr.roleTypeIdTo IN ('HOSPITAL-ADMIN', 'HOSPITAL-OWNER', 'HOSPITAL')")
		 List<String> findPartyIdsByOwnerAndAdmin(@Param("partyIdFrom") String partyIdFrom);
		 
		 @Query(value = "SELECT ROLE_TYPE_ID_TO FROM PARTY_RELATIONSHIP WHERE PARTY_ID_TO = :partyIdTo", nativeQuery = true)
		 String getRoleTypesByPartyIdTo(@Param("partyIdTo") String partyIdTo);
		 
		 @Query("SELECT pr FROM PartyRelationship pr WHERE pr.partyIdTo = :partyIdTo")
		 Optional<PartyRelationship> findFirstByPartyIdTo(@Param("partyIdTo") String partyIdTo);
		 
		 
		 @Query("SELECT pr FROM PartyRelationship pr " +
		           "WHERE pr.partyIdTo = :partyIdTo AND pr.roleTypeIdTo = :roleTypeIdTo")
		    List<PartyRelationship> findPartyRelationshipByPartyIdTo(
		            @Param("partyIdTo") String partyIdTo,
		            @Param("roleTypeIdTo") String roleTypeIdTo
		    );

		    @Query("SELECT pr FROM PartyRelationship pr " +
		           "WHERE pr.partyIdFrom = :partyIdFrom AND pr.roleTypeIdFrom = :roleTypeIdFrom")
		    List<PartyRelationship> findPartyRelationshipByPartyIdFrom(
		            @Param("partyIdFrom") String partyIdFrom,
		            @Param("roleTypeIdFrom") String roleTypeIdFrom
		    );
		    
		    
			@Query("SELECT pr.partyIdFrom FROM PartyRelationship pr WHERE pr.partyIdTo = :patientId AND pr.partyIdFrom = :grandParentId")
			String findGrandParentIdByPartyId(@Param("patientId") String patientId,@Param("grandParentId") String grandParentId);
			
			@Query("SELECT pr.partyIdFrom FROM PartyRelationship pr WHERE pr.partyIdTo = :partyIdTo AND pr.roleTypeIdFrom <> 'HOSPITAL-OWNER'")
				String findIsSameOrganizationParent(@Param("partyIdTo") String partyId);

			@Query("SELECT pr.partyIdFrom FROM PartyRelationship pr WHERE pr.partyIdTo = :partyId AND pr.roleTypeIdTo = :roleType")
			List<String> findPartyIdFromByPartyIdToAndRoleTypeIdTo(@Param("partyId") String partyId, @Param("roleType") String roleType);
			
			@Modifying
		    @Transactional
		    @Query("DELETE FROM PartyRelationship pr WHERE pr.partyIdFrom = :partyIdFrom AND pr.partyIdTo = :partyIdTo")
		    void deleteByPartyIdFromAndPartyIdTo(@Param("partyIdFrom") String partyIdFrom, @Param("partyIdTo") String partyIdTo);
}
