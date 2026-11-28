package com.health.users.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.health.auth.dto.UserLoginCredentials;
import com.health.model.entity.UserLogin;
import com.health.users.dto.UserPhoneDTO;

/**
 * Repository interface for the UserLogin entity.
 * Provides CRUD operations and custom query methods.
 */

@Repository
public interface UserLoginRepository extends JpaRepository<UserLogin, String> {
	
	 Optional<UserLogin> findByUserLoginId(String userLoginId);
	 
	 @Query("SELECT u FROM UserLogin u WHERE u.party.partyId = :partyId")
	 Optional<UserLogin> findByPartyId(@Param("partyId") String partyId);
	 
	 @Query("SELECT u.userLoginId FROM UserLogin u WHERE u.party.partyId = :partyId")
	 String findOnlyUserLoginId(@Param("partyId") String partyId);
	 
	 @Query("SELECT u.party.partyId FROM UserLogin u WHERE u.userLoginId = :userLoginId")
	 String findOnlyPartyId(@Param("userLoginId") String userLoginId);
	 
	 @Query("SELECT new com.health.users.dto.UserPhoneDTO(u.primaryPhone, u.mobileCountryCode) " +
		       "FROM UserLogin u WHERE u.party.partyId = :partyId")
	 Optional<UserPhoneDTO> findUserLoginAndPhoneDetails(@Param("partyId") String partyId);

	Optional<UserLogin> findByMobileNumberAndCountryCode(String mobileNumber, String countryCode);
	
	@Query("SELECT u.primaryPhone, u.mobileCountryCode FROM UserLogin u WHERE u.party.partyId = :partyId")
	List<Object[]> findPhoneAndCountryCodeByPartyId(@Param("partyId") String partyId);

	
	@Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM UserLogin u WHERE u.party.partyId = :partyId AND u.currentPassword IS NOT NULL")
	boolean existsByCurrentPassword(@Param("partyId") String partyId);

	@Query("SELECT pr.roleTypeId FROM PartyRole pr WHERE pr.partyId = :partyId")
	List<String> findRoleByPartyId(@Param("partyId") String partyId);
	
	boolean existsByUserLoginId(String userLoginId);
	
	//Checks if a user login exists with the specified mobile number and country code.
	boolean existsByMobileNumberAndCountryCode(String mobileNumber, String countryCode);
	
	@Modifying
	@Transactional
	@Query("UPDATE UserLogin u SET u.hasLoggedOut = 'Y' WHERE u.party.partyId IN :partyIds")
	void bulkForceLogout(@Param("partyIds") List<String> partyIds);

	@Modifying
	@Transactional
	@Query("UPDATE UserLogin u SET u.currentPassword = NULL WHERE u.party.partyId IN :partyIds")
	void bulkClearPassword(@Param("partyIds") List<String> partyIds);

	@Modifying
    @Transactional
	@Query("UPDATE UserLogin u SET u.userLoginId = :userLoginId WHERE u.party.partyId = :partyId")
	void updateUserLoginIdByPartyId(
	    @Param("userLoginId") String userLoginId,
	    @Param("partyId") String partyId
	);

	@Modifying
    @Transactional
    @Query("UPDATE UserSetting us SET us.id.userLoginId = :newId WHERE us.partyId = :partyId")
    void updateUserSetting(@Param("newId") String newId, @Param("partyId") String partyId);

	@Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM UserLogin u WHERE u.primaryPhone = :primaryPhone")
	boolean existsByPrimaryNumber(@Param("primaryPhone") String mobileNumber);
	
	@Query("SELECT u.userLoginId AS userLoginId, u.currentPassword AS currentPassword FROM UserLogin u WHERE u.userLoginId = :userLoginId")
	Optional<UserLoginCredentials> findUserLoginCredentials(@Param("userLoginId") String userLoginId);
	
	//boolean existsByUserLoginIdOrMobileNumber(String userLoginId, String mobileNumber);
	
	@Query("SELECT ul.userLoginId FROM PartyRelationship pr JOIN UserLogin ul ON pr.partyIdFrom = ul.party.partyId WHERE pr.partyIdTo = :partyId")
	String findParentEmailByPartyId(@Param("partyId") String partyId);
	
	@Query("""
		    SELECT u FROM UserLogin u
		    WHERE u.userLoginId = :userLoginId
		      AND u.otpExpiresAt IS NULL
		    """)
	Optional<UserLogin> findActiveUserWithOtpById(@Param("userLoginId") String userLoginId);
	
	@Query("SELECT u FROM UserLogin u WHERE u.userLoginId = :userLoginId")
	UserLogin findByOnlyUserLoginId(@Param("userLoginId") String userLoginId);
	
//	@Query(value = """
//	        SELECT u.*
//	        FROM USER_LOGIN u
//	        WHERE TRIM(REPLACE(u.MOBILE_NUMBER, ' ', '')) = TRIM(REPLACE(:mobileNumber, ' ', ''))
//	          AND LOWER(TRIM(u.COUNTRY_CODE)) = LOWER(TRIM(:countryCode))
//	          AND u.OTP_EXPIRES_AT IS NULL
//	        LIMIT 1
//	        """, nativeQuery = true)
//	Optional<UserLogin> findActiveUserByMobileNumberAndCountryCode(
//	        @Param("mobileNumber") String mobileNumber,
//	        @Param("countryCode") String countryCode);
	
	@Query(value = """
	        SELECT u.*
	        FROM USER_LOGIN u
	        WHERE TRIM(REPLACE(u.MOBILE_NUMBER, ' ', '')) = TRIM(REPLACE(:mobileNumber, ' ', ''))
	          AND LOWER(TRIM(u.COUNTRY_CODE)) = LOWER(TRIM(:countryCode))
	        LIMIT 1
	        """, nativeQuery = true)
	Optional<UserLogin> findActiveUserByMobileNumberAndCountryCode(
	        @Param("mobileNumber") String mobileNumber,
	        @Param("countryCode") String countryCode);
	
	@Query(value = """
	        SELECT u.*
	        FROM USER_LOGIN u
	        WHERE TRIM(REPLACE(u.MOBILE_NUMBER, ' ', '')) = TRIM(REPLACE(:mobileNumber, ' ', ''))
	          AND LOWER(TRIM(u.COUNTRY_CODE)) = LOWER(TRIM(:countryCode)) AND u.USER_LOGIN_ID = :userLoginId
	          AND u.OTP_EXPIRES_AT IS NOT NULL
	        LIMIT 1
	        """, nativeQuery = true)
	Optional<UserLogin> findActiveUserByUserLoginIdAndMobileAndCode(
	        @Param("mobileNumber") String mobileNumber,
	        @Param("countryCode") String countryCode,
	        @Param("userLoginId") String userLoginId);
}
