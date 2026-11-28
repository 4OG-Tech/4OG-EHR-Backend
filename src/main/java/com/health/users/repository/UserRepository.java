package com.health.users.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.Party;
import com.health.users.dto.UserDetailsDTO;

/**
 * Repository interface for the UserLogin entity.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface UserRepository extends JpaRepository<Party, String> {
	
	@Query(value = """
		    SELECT DISTINCT
		        P.PARTY_ID AS partyId, 
		        CASE 
		            WHEN P.PERSONAL_TITLE IS NOT NULL AND P.PERSONAL_TITLE != '' 
		                THEN CONCAT(P.PERSONAL_TITLE, '. ', P.FIRST_NAME, ' ', P.LAST_NAME) 
		            ELSE CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) 
		        END AS userName,

		        CASE 
		            WHEN UR.ROLE_NAME IS NOT NULL THEN 
		                CASE UR.ROLE_NAME
		                    WHEN 'Admin' THEN 'Admin'
		                    WHEN 'Front-Office-User' THEN 'Front Office User'
		                    WHEN 'Lab Technician' THEN 'Lab Technician'
		                    WHEN 'Pharmacist' THEN 'Pharmacist'
		                    WHEN 'Doctor' THEN 'Doctor'
		                    ELSE 'Hospital User'
		                END
		            WHEN PR.PARTY_ID_FROM = PR.PARTY_ID_TO THEN 'Owner'
		            WHEN RT.DESCRIPTION IS NOT NULL THEN RT.DESCRIPTION
		            WHEN PY.STATUS_ID = 'PARTY_CANCELLED' THEN 'Need To Migrate'
		            ELSE NULL
		        END AS role,

		        DATE(PY.CREATED_DATE) AS createdDate,
		        PY.CREATED_DATE,
		        PR.PARTY_ID_FROM,
                PR.PARTY_ID_TO

		    FROM PERSON P
		    INNER JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
		    INNER JOIN PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
		    INNER JOIN PARTY_ROLE PL ON P.PARTY_ID = PL.PARTY_ID
		    INNER JOIN ROLE_TYPE RT ON RT.ROLE_TYPE_ID = PL.ROLE_TYPE_ID
		    LEFT JOIN USER_ROLE UR ON UR.USER_PARTY_ID = P.PARTY_ID

		    WHERE 
		        PR.PARTY_ID_FROM = :partyId 
		        AND (
		            (:status = 'notactivated' AND (PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING')) OR
		            (:status = 'suspended' AND PY.STATUS_ID = 'PARTY_DISABLED') OR
		            (:status = 'active' AND PY.STATUS_ID = 'PARTY_ACTIVATED') OR
		            (:status = 'deactivated' AND PY.STATUS_ID = 'PARTY_CANCELLED')
		        )
		        AND PL.ROLE_TYPE_ID NOT IN ('PATIENT', 'AUTHORIZED_USER')
		        AND (CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%') OR P.PARTY_ID LIKE CONCAT('%', :search, '%'))

		    ORDER BY 
		        CASE 
		            WHEN PR.PARTY_ID_FROM = PR.PARTY_ID_TO THEN 1
		            ELSE 2
		        END,
		        PY.CREATED_DATE DESC
		""", nativeQuery = true)
		Page<Object[]> findAllUsers(@Param("partyId") String partyId, @Param("status") String status, 
		                            @Param("search") String search, Pageable pageable);

		
		@Query("""
			    SELECT COUNT(pl.partyId) 
			    FROM PartyRelationship pr 
			    JOIN PartyRole pl ON pr.partyIdTo = pl.partyId AND pr.roleTypeIdTo = pl.roleTypeId
			    WHERE pr.partyIdFrom = :partyId AND pl.roleTypeId = :roleName
			""")
		int findUserCountByRole(@Param("partyId") String partyId, 
			                        @Param("roleName") String roleName);

		@Query("SELECT com.complimentaryUsers FROM ComplimentaryUsersPerPlan com WHERE com.planName = :planName")
		Integer findComplimentaryUsersCountByPlanName(@Param("planName") String planName);
		
		@Query("SELECT new com.health.users.dto.UserDetailsDTO( " +
			       "  p.partyId, p.firstName, p.lastName, p.gender, p.personalTitle, " +
			       "  pr.roleTypeId, pg.groupName, " +
			       " CASE "
			       + "  WHEN aul.userLoginId IS NOT NULL THEN aul.userLoginId "
			       + "  ELSE COALESCE(ul.userLoginId, '') "
			       + "END ," +
			       "  COALESCE(ul.mobileNumber, ''), " +
			       "  COALESCE(ul.countryCode, ''), " +
			       "  COALESCE(pq.qualificationDesc, ''), " +
			       "  COALESCE(d.licenseNumber, ''), " +
			       "  aul.auxiliaryUserName, " +
			       "  prty.status.statusId,"
			       + "p.npiNumber " +
			       ") " +
			       "FROM Person p " +
			       "JOIN Party prty ON p.partyId = prty.partyId " +
			       "JOIN PartyRole pr ON p.partyId = pr.party.partyId " +
			       "JOIN PartyRelationship prl ON p.partyId = prl.partyIdTo " +
			       "JOIN PartyGroup pg ON prl.partyIdFrom = pg.partyId " +
			       "LEFT JOIN UserLogin ul ON ul.party.partyId = p.partyId " +
			       "LEFT JOIN AuxiliaryUserLogin aul ON aul.party.partyId = p.partyId " +
			       "LEFT JOIN PartyQual pq ON p.partyId = pq.partyId " +
			       "LEFT JOIN Doctor d ON p.partyId = d.partyId " +
			       "WHERE p.partyId = :partyId")
		UserDetailsDTO findUserDetailsByPartyId(@Param("partyId") String partyId);

		
		@Query("SELECT new com.health.users.dto.UserDetailsDTO( " +
			       "p.partyId, p.firstName, p.lastName, p.gender, p.personalTitle, " +
			       " 'HOSPITAL-OWNER' as roleTypeId, pg.groupName, ul.userLoginId," +
			       "COALESCE(ul.mobileNumber, ''), " +
			       "COALESCE(ul.countryCode, ''), " + 
			       "COALESCE(pq.qualificationDesc, ''), " +
			       "COALESCE(d.licenseNumber, ''), " +
			       "p.firstName As auxiliaryUserName, " +
			       "prty.status.statusId, " + 
			       "p.npiNumber " +
			       ") " +
			       "FROM Person p " +
			       "JOIN Party prty ON p.partyId = prty.partyId " + 
			       "JOIN PartyRelationship prl ON p.partyId = prl.partyIdTo " +
			       "JOIN PartyGroup pg ON prl.partyIdFrom = pg.partyId " +
			       "LEFT JOIN UserLogin ul ON ul.party.partyId = p.partyId " +
			       "LEFT JOIN PartyQual pq ON p.partyId = pq.partyId " +
			       "LEFT JOIN Doctor d ON p.partyId = d.partyId " +
			       "WHERE p.partyId = :partyId")
		UserDetailsDTO findHospitalDetailsByPartyId(@Param("partyId") String partyId);
		
		@Query("SELECT s.specialtyName " +
			       "FROM PartySpecialty ps " +
			       "JOIN ps.specialty s " +
			       "WHERE ps.party.partyId = :partyId")
		List<String> findSpecialtyNamesByPartyId(@Param("partyId") String partyId);
		
		@Query("SELECT pcs.specialtyName " +
			       "FROM PartyCustomSpecialty pcs " +
			       "WHERE pcs.id.partyId = :partyId")
		List<String> findCustomSpecialtyNamesByPartyId(@Param("partyId") String partyId);
		
		@Query(value = "SELECT s.SPECIALTY_NAME " +
	               "FROM PARTY_SPECIALTY ps " +
	               "JOIN SPECIALTY s ON ps.SPECIALTY_ID = s.SPECIALTY_ID " +
	               "WHERE ps.PARTY_ID = :partyId " +
	               "UNION " +
	               "SELECT pcs.SPECIALTY_NAME " +
	               "FROM PARTY_CUSTOM_SPECIALTY pcs " +
	               "WHERE pcs.PARTY_ID = :partyId", 
	       nativeQuery = true)
	List<String> findAllSpecialtyNamesByPartyId(@Param("partyId") String partyId);

		@Query("SELECT ul.currentPassword FROM UserLogin ul JOIN AuxiliaryUserLogin aul ON ul.party.partyId = aul.party.partyId WHERE aul.userLoginId = :userLoginId AND ul.currentPassword IS NOT NULL")
		String findAuxiliaryUserOldPasswordByEmail(@Param("userLoginId") String userLoginId);
}
