package com.health.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.common.dto.AuxiliaryUserDTO;
import com.health.model.entity.AuxiliaryUserLogin;

@Repository
public interface AuxiliaryUserLoginRepository extends JpaRepository<AuxiliaryUserLogin, Long> {

	@Query("SELECT COUNT(au.auxiliaryUserId) FROM AuxiliaryUserLogin au WHERE au.userLoginId = :userLoginId")
	int findCountOfSameAuxiliaryUserByEmail(@Param("userLoginId") String userLoginId);
	
	@Query("""
		    SELECT CASE WHEN EXISTS (
		        SELECT 1 FROM AuxiliaryUserLogin au 
		        WHERE au.userLoginId = :userLoginId AND au.parentParty.partyId = :parentPartyId
		    ) THEN TRUE ELSE FALSE END
		""")
	boolean existsByUserLoginIdAndParentPartyId(@Param("userLoginId") String userLoginId, @Param("parentPartyId") String parentPartyId);
	
	@Query("SELECT au.party.partyId FROM AuxiliaryUserLogin au WHERE au.userLoginId = :userLoginId")
	String findPartyIdByUserLoginId(@Param("userLoginId") String userLoginId);
	
	@Query("SELECT au.party.partyId FROM AuxiliaryUserLogin au WHERE au.userLoginId = :userLoginId")
	List<String> findListPartyIdByUserLoginId(@Param("userLoginId") String userLoginId);
	
	@Query("SELECT au.userLoginId FROM AuxiliaryUserLogin au WHERE au.party.partyId = :partyId")
	String findUserLoginIdByPartyId(@Param("partyId") String partyId);
	
	@Query("""
	    SELECT 
	        au.auxiliaryUserName,
	        CASE 
	            WHEN au.isPharmacyUser = 'Y' THEN 'PHARMACY-USER'
	            WHEN au.isLabUser = 'Y' THEN 'LAB-USER'
	            ELSE 'UNKNOWN'
	        END
	    FROM AuxiliaryUserLogin au
	    WHERE au.userLoginId = :userLoginId
	""")
	List<Object[]> findUserNameAndRoleByUserLoginId(@Param("userLoginId") String userLoginId);
	
	@Query("SELECT au FROM AuxiliaryUserLogin au WHERE au.party.partyId = :partyId")
	Optional<AuxiliaryUserLogin> findByPartyId(@Param("partyId") String partyId);
	
	@Query("SELECT au FROM AuxiliaryUserLogin au WHERE au.userLoginId = :userLoginId")
	List<AuxiliaryUserLogin> findByUserLoginId(@Param("userLoginId") String userLoginId);
	
	@Query(value = "SELECT PARTY_ID FROM AUXILIARY_USER_LOGIN WHERE USER_LOGIN_ID = :userLoginId LIMIT 1", nativeQuery = true)
    String findFirstPartyIdByUserLoginId(@Param("userLoginId") String userLoginId);
	
	
	@Query(value = """
		    SELECT 
		        AUL.PARTY_ID AS partyId,
		        AUL.AUXILIARY_USER_NAME AS name,
		        AUL.USER_LOGIN_ID AS mail,
		        UL.PRIMARY_PHONE AS primaryPhone,
		        UL.COUNTRY_CODE AS countryCode,
		        UL.MOBILE_COUNTRY_CODE AS mobileCountryCode
		    FROM AUXILIARY_USER_LOGIN AUL
		    LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = AUL.PARTY_ID
		    WHERE AUL.PARENT_PARTY_ID = :parentPartyId
		      AND AUL.USER_STATUS = 'ACCEPTED'
		      AND (
		           (:type = 'lab' AND AUL.IS_LAB_USER = 'Y') OR 
		           (:type = 'pharmacy' AND AUL.IS_PHARMACY_USER = 'Y')
		      )
		      AND (
		           :search IS NULL OR
		           LOWER(AUL.PARTY_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
		           LOWER(AUL.AUXILIARY_USER_NAME) LIKE LOWER(CONCAT('%', :search, '%')) OR
		           LOWER(AUL.USER_LOGIN_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
		           LOWER(UL.PRIMARY_PHONE) LIKE LOWER(CONCAT('%', :search, '%'))
		      )
		""", nativeQuery = true)
		List<AuxiliaryUserDTO> findAuxiliaryUsers(@Param("parentPartyId") String parentPartyId,
		                                        @Param("type") String type,
		                                        @Param("search") String search);
	
	@Query("SELECT au.auxiliaryUserName FROM AuxiliaryUserLogin au WHERE au.party.partyId = :partyId")
	String findAuxiliaryUserNameByPartyId(@Param("partyId") String partyId);
	
	@Query("SELECT au.userStatus FROM AuxiliaryUserLogin au WHERE au.userLoginId = :userLoginId AND au.party.partyId = :partyId")
	String findAuxiliaryUserStatusByUserLoginIdAndPartyId(@Param("userLoginId") String userLoginId, @Param("partyId") String partyId);

	boolean existsByUserLoginId(String userLoginId);
	
	@Query("SELECT a.parentParty.partyId FROM AuxiliaryUserLogin a WHERE a.party.partyId = :partyId")
	List<String> getFindAllParentIdsByPartyId(@Param("partyId") String partyId);



}
