package com.health.common.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.external.dto.PersonAddressDTO;
import com.health.model.entity.Person;

@Repository
public interface PersonRepository extends JpaRepository<Person, String> {
	
	@Query("SELECT p.firstName, p.lastName, p.personalTitle, pr.roleTypeId FROM Person p JOIN PartyRole pr ON p.partyId = pr.partyId WHERE p.partyId = :partyId")
	List<String[]> findNameAndRoleByPartyId(@Param("partyId") String partyId);
	
	@Query("SELECT p.firstName, p.lastName, p.personalTitle FROM Person p WHERE p.partyId = :partyId")
    List<Object[]> findPersonNameByPartyId(@Param("partyId") String partyId);
	
    @Query(value = "SELECT p.GENDER, p.BIRTH_DATE FROM PERSON p WHERE p.PARTY_ID = :partyId", nativeQuery = true)
    List<Object[]> findSexualOrientationAndBirthDate(@Param("partyId") String partyId);
    
    @Query(value = "SELECT PREFER_LANGUAGE FROM PERSON WHERE PARTY_ID= :partyId", nativeQuery = true)
    String findLanguage(@Param("partyId") String partyId);
    
    @Query(value = "SELECT TEXT_NOTIFICATIONS FROM PERSON WHERE PARTY_ID= :partyId", nativeQuery = true)
    String findSmsNotification(@Param("partyId") String partyId);
    
    @Query(value = "SELECT REMINDER_SMS_INTERVAL FROM PERSON WHERE PARTY_ID= :partyId", nativeQuery = true)
    String findSmsReminder(@Param("partyId") String partyId);
    
    @Query(value = "SELECT EMAIL_NOTIFICATIONS FROM PERSON WHERE PARTY_ID= :partyId", nativeQuery = true)
    String findEmailNotification(@Param("partyId") String partyId);
    
    @Query(value = "SELECT REMINDER_EMAIL_INTERVAL FROM PERSON WHERE PARTY_ID= :partyId", nativeQuery = true)
    String findEmailReminder(@Param("partyId") String partyId);
    
    @Query(value = "SELECT MESS_NOTIFICATIONS FROM PERSON WHERE PARTY_ID= :partyId", nativeQuery = true)
    String findMessageNotification(@Param("partyId") String partyId);
    
    @Query(value = "SELECT CHC_LABEL FROM PERSON WHERE PARTY_ID= :partyId", nativeQuery = true)
    String findChcLabel(@Param("partyId") String partyId);
    
    @Query(value = """
    			SELECT p.FIRST_NAME AS firstName, p.LAST_NAME AS lastName, p.PARTY_ID AS partyId FROM PERSON p WHERE p.PARTY_ID = :partyId
    		""", nativeQuery = true)
    
    Map<String, Object> findPersonByPartyId(@Param("partyId") String partyId);
    
    @Query(value = """
			SELECT p.FIRST_NAME AS firstName, p.LAST_NAME AS lastName, p.PARTY_ID AS partyId, ul.USER_LOGIN_ID AS userLoginId FROM PERSON p 
			JOIN USER_LOGIN ul ON  p.PARTY_ID=ul.PARTY_ID 
			WHERE p.PARTY_ID = :partyId
		""", nativeQuery = true)

    Map<String, Object> findPersonAndUserLoginByPartyId(@Param("partyId") String partyId);
    
    Optional<Person> findByPartyId(String partyId);
    
    @Query(value = "SELECT p.BIRTH_DATE FROM PERSON p WHERE p.PARTY_ID = :partyId", nativeQuery = true)
    LocalDate findBirthDate(@Param("partyId") String partyId);
    
    @Query(value = """
            SELECT 
                P.PARTY_ID,
                P.FIRST_NAME,
                P.MIDDLE_NAME,
                P.LAST_NAME,
                P.GENDER,
                P.BIRTH_DATE,
                PA.ADDRESS1,
                PA.CITY,
                PA.POSTAL_CODE,
                P.LIFE_POINT_ID,
                G.GEO_NAME
            FROM PERSON P
            JOIN PARTY_CONTACT_MECH PCM ON P.PARTY_ID = PCM.PARTY_ID
            JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID
            JOIN GEO G ON PA.STATE_PROVINCE_GEO_ID = G.GEO_ID
            WHERE P.PARTY_ID = :partyId
            LIMIT 1
            """, nativeQuery = true)
    Map<String, Object> getPatientDetailForLifePoint(@Param("partyId") String partyId);
    
    @Query(value = """
            SELECT 
                P.PARTY_ID,
                P.FIRST_NAME,
                P.LAST_NAME,
                P.GENDER,
                P.BIRTH_DATE,
                II.ADDRESS_LINE1,
                II.ADDRESS_LINE2,
                II.CITY,
                II.POSTAL_CODE,
                II.STATE_PROVINCE_GEO_ID
            FROM PERSON P
            JOIN INSURANCE_INFORMATION II 
                ON P.PARTY_ID = II.PARTY_ID
            WHERE P.PARTY_ID = :partyId
            LIMIT 1
            """, nativeQuery = true)
    Map<String, Object> rcmGetPatientDetails(@Param("partyId") String partyId);
    
    @Query(value = """
			           SELECT 
			    CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) AS name,
			    p.GENDER AS gender,
			    p.BIRTH_DATE AS birthDate,
			    pa.ADDRESS1 AS address1,
			    pa.ADDRESS2 AS address2,
			    pa.CITY AS city,
			    pa.POSTAL_CODE AS postalCode,
			    pa.COUNTRY_GEO_ID AS countryGeoId,
			    pa.STATE_PROVINCE_GEO_ID AS stateProvinceGeoId,
			    ii.INSURANCE_NUMBER AS insuranceNumber
			FROM PERSON p
			LEFT JOIN PARTY_CONTACT_MECH pcm ON pcm.PARTY_ID = p.PARTY_ID
			LEFT JOIN CONTACT_MECH cm 
			       ON cm.CONTACT_MECH_ID = pcm.CONTACT_MECH_ID 
			      AND cm.CONTACT_MECH_TYPE_ID = 'POSTAL_ADDRESS'
			LEFT JOIN POSTAL_ADDRESS pa ON pa.CONTACT_MECH_ID = cm.CONTACT_MECH_ID
			LEFT JOIN INSURANCE_INFORMATION ii ON ii.PARTY_ID = p.PARTY_ID
			WHERE p.PARTY_ID = :partyId
			LIMIT 1
            """, nativeQuery = true)
        PersonAddressDTO findPersonWithAddress(@Param("partyId") String partyId);
    
    @Query("""
		SELECT
		CASE 
	       WHEN p.personalTitle IS NOT NULL AND p.personalTitle != '' 
             THEN CONCAT(p.personalTitle, '. ', p.firstName, ' ', p.lastName) 
	       ELSE CONCAT(p.firstName, ' ', p.lastName) 
	    END AS fullName 
	    FROM Person p WHERE p.partyId = :partyId
		""")
    String findFullNameByPartyId(@Param("partyId") String partyId);

}
