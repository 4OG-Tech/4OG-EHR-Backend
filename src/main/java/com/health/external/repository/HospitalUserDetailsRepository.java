package com.health.external.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.external.dto.EprescribingHospitalDetailsResponseDTO;
import com.health.external.dto.EprescribingUserDetailsResponseDTO;
import com.health.external.dto.LabOrderUserDetailsResponseDTO;
import com.health.external.dto.RcmUserDetailsResponseDTO;
import com.health.model.entity.UserLogin;

@Repository
public interface HospitalUserDetailsRepository extends JpaRepository<UserLogin, String> {

    @Query(value = """
        SELECT 
            ul.USER_LOGIN_ID AS userLoginId,
            ul.COUNTRY_CODE AS countryCode,
            ul.MOBILE_NUMBER AS mobileNumber,
            pg.GROUP_NAME AS groupName,
            pa.ADDRESS1 AS address1,
            pa.ADDRESS2 AS address2,
            pa.CITY AS city,
            pa.STATE_PROVINCE_GEO_ID AS stateProvinceGeoId,
            pa.POSTAL_CODE AS postalCode
        FROM USER_LOGIN ul
        JOIN PARTY_GROUP pg ON ul.PARTY_ID = pg.PARTY_ID
        JOIN PARTY_CONTACT_MECH pcm ON ul.PARTY_ID = pcm.PARTY_ID
        JOIN CONTACT_MECH cm ON pcm.CONTACT_MECH_ID = cm.CONTACT_MECH_ID
            AND cm.CONTACT_MECH_TYPE_ID = 'POSTAL_ADDRESS'
        JOIN POSTAL_ADDRESS pa ON cm.CONTACT_MECH_ID = pa.CONTACT_MECH_ID
        WHERE ul.PARTY_ID = :partyId
        """, nativeQuery = true)
    List<EprescribingHospitalDetailsResponseDTO> findUserDetailsByPartyId(@Param("partyId") String partyId);
    
    @Query(value = "SELECT p.PARTY_ID,p.FIRST_NAME, p.LAST_NAME, p.BIRTH_DATE, ul.COUNTRY_CODE, ul.MOBILE_NUMBER, ul.USER_LOGIN_ID " +
        "FROM PARTY_RELATIONSHIP pr " +
        "JOIN USER_LOGIN ul ON pr.PARTY_ID_TO = ul.PARTY_ID " +
        "JOIN PERSON p ON pr.PARTY_ID_TO = p.PARTY_ID " +
        "JOIN PARTY_FEATURE_PRICE pfp ON pr.PARTY_ID_TO = pfp.PARTY_ID_TO " +
        "LEFT JOIN E_PRESCRIBING_FORM epf ON epf.PARTY_ID = pr.PARTY_ID_TO " +
        "WHERE pr.PARTY_ID_FROM = :partyId " +
        "AND pr.ROLE_TYPE_ID_TO IN ('DOCTOR','HOSPITAL-OWNER','HOSPITAL-USER', 'HOSPITAL-ADMIN', 'HOSPITAL') " +
        "AND epf.PARTY_ID IS NULL " +
        "AND (:searchString IS NULL OR :searchString = '' " +
        "     OR LOWER(p.FIRST_NAME) LIKE LOWER(CONCAT('%', :searchString, '%')) " +
        "     OR LOWER(p.LAST_NAME) LIKE LOWER(CONCAT('%', :searchString, '%')))",
	    nativeQuery = true)
	List<EprescribingUserDetailsResponseDTO> getUserDetailsByPartyId(
			@Param("partyId") String partyId,
            @Param("searchString") String searchString);

    @Query(value = "SELECT p.PARTY_ID,p.FIRST_NAME, p.LAST_NAME, p.BIRTH_DATE, ul.COUNTRY_CODE, ul.MOBILE_NUMBER, ul.USER_LOGIN_ID " +
            "FROM PARTY_RELATIONSHIP pr " +
            "JOIN USER_LOGIN ul ON pr.PARTY_ID_TO = ul.PARTY_ID " +
            "JOIN PERSON p ON pr.PARTY_ID_TO = p.PARTY_ID " +
            "JOIN PARTY_FEATURE_PRICE pfp ON pr.PARTY_ID_TO = pfp.PARTY_ID_TO " +
            "LEFT JOIN RCM_ENROLLMENT_FORM epf ON epf.PARTY_ID = pr.PARTY_ID_TO " +
            "WHERE pr.PARTY_ID_FROM = :partyId " +
            "AND pr.ROLE_TYPE_ID_TO IN ('DOCTOR','HOSPITAL-OWNER','HOSPITAL-USER', 'HOSPITAL-ADMIN', 'HOSPITAL') " +
            "AND epf.PARTY_ID IS NULL " +
            "AND (:searchString IS NULL OR :searchString = '' " +
            "     OR LOWER(p.FIRST_NAME) LIKE LOWER(CONCAT('%', :searchString, '%')) " +
            "     OR LOWER(p.LAST_NAME) LIKE LOWER(CONCAT('%', :searchString, '%')))",
            nativeQuery = true)
        List<RcmUserDetailsResponseDTO> getRcmUserDetailsByPartyId(
                @Param("partyId") String partyId,
                @Param("searchString") String searchString);  

    @Query(value = "SELECT p.PARTY_ID,p.FIRST_NAME, p.LAST_NAME, ul.USER_LOGIN_ID, p.NPI_NUMBER " +
            "FROM PARTY_RELATIONSHIP pr " +
            "JOIN USER_LOGIN ul ON pr.PARTY_ID_TO = ul.PARTY_ID " +
            "JOIN PERSON p ON pr.PARTY_ID_TO = p.PARTY_ID " +
            "JOIN PARTY_FEATURE_PRICE pfp ON pr.PARTY_ID_TO = pfp.PARTY_ID_TO " +
            "LEFT JOIN LABORDER_FORM epf ON epf.PARTY_ID_TO = pr.PARTY_ID_TO " +
            "JOIN PARTY py ON py.PARTY_ID = pr.PARTY_ID_TO " + 
            "WHERE pr.PARTY_ID_FROM = :partyId " +
            "AND pr.ROLE_TYPE_ID_TO IN ('DOCTOR','HOSPITAL-OWNER','HOSPITAL-USER', 'HOSPITAL-ADMIN') " +
            "AND epf.PARTY_ID_TO IS NULL " +
            "AND py.STATUS_ID = 'PARTY_ACTIVATED' " +        
            "AND (:searchString IS NULL OR :searchString = '' " +
            "     OR LOWER(p.FIRST_NAME) LIKE LOWER(CONCAT('%', :searchString, '%')) " +
            "     OR LOWER(p.LAST_NAME) LIKE LOWER(CONCAT('%', :searchString, '%')))",
            nativeQuery = true)
        List<LabOrderUserDetailsResponseDTO> getLabUserDetailsByPartyId(
                @Param("partyId") String partyId,
                @Param("searchString") String searchString);
    
}

