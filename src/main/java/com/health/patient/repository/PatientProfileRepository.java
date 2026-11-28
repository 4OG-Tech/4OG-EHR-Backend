package com.health.patient.repository;


import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Patient;
import com.health.patient.dto.CareTeamMemberDTO;
import com.health.patientIntake.dto.HealthcareDocumentProjection;

@Repository
public interface PatientProfileRepository extends JpaRepository<Patient, String> {

    @Query(value = """
        SELECT 
            PT.CREATED_DATE as DateCreated,
            PR.PARTY_ID as UHiD, 
            P.PATIENT_TYPE as PatientType,
            PR.MARITAL_STATUS as maritalStatus, 
            PR.ETHNICITY as ethnicity, 
            PR.SEXUAL_ORIENTATION as sexualOrientation, 
            PR.BIRTH_DATE as birthDate,
            PR.PREFER_LANGUAGE as preferLanguage, 
            PR.INSURANCE as insurance,
            PR.NID as governmentId, 
            PR.LAST_NAME as lastName, 
            PR.FIRST_NAME as firstName, 
            PR.GENDER as gender, 
            PR.SUB_RACE as subRace, 
            PR.RACE as race, 
            PR.OCCUPATION as occupation, 
            UL.MOBILE_NUMBER as mobile, 
            UL.MOBILE_COUNTRY_CODE as mobileCountryCode, 
            UL.PRIMARY_PHONE as primaryPhone, 
            UL.COUNTRY_CODE as countryCode, 
            UL.USER_LOGIN_ID as email, 
            PRD.DATA_RESOURCE_ID as dataResourceId, 
            PRD.TYPE as profileImageType, 
            P.BLOOD_GROUP_ID as bloodGroupId,
            PR.PERSONAL_TITLE as title,
            PR.MIDDLE_NAME as middleName, 
            PR.PREVIOUS_NAME as previousName, 
            PR.DEATH_DATE as deathDate,
            PA.NOTES as notes,
            PR.ARCHIVE_PATIENT as isArchived
        FROM PATIENT P
        LEFT JOIN PARTY PT ON P.PARTY_ID = PT.PARTY_ID
        LEFT JOIN PERSON PR ON P.PARTY_ID = PR.PARTY_ID
        LEFT JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
        LEFT JOIN PARTY_IMAGE_DATA_RESOURCE PRD
            ON P.PARTY_ID = PRD.PARTY_ID 
            AND PRD.TYPE = 'PROFILE'
        LEFT JOIN PARTY_CONTACT_MECH PCM ON P.PARTY_ID = PCM.PARTY_ID
        LEFT JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID
        WHERE P.PARTY_ID = :partyId
    """, nativeQuery = true)
    List<Object[]> findPatientProfileByPartyId(@Param("partyId") String partyId);
    
    @Query(value = """
        SELECT H.PARTY_ID, P.FIRST_NAME, P.LAST_NAME, UL.USER_LOGIN_ID, 
            H.HEALTH_CARE_VISIT_ID, H.DATE AS APPOINTMENT_DATE, 
            TIME(H.FROM_DATE) AS APPOINTMENT_TIME , P.PERSONAL_TITLE as title,
            H.CALENDAR_ID,H.PARTY_ID_TO
        FROM HEALTH_CARE_CALENDAR H 
        JOIN PERSON P ON P.PARTY_ID = H.PARTY_ID 
        JOIN USER_LOGIN UL ON UL.PARTY_ID = H.PARTY_ID_TO 
        WHERE H.PARTY_ID_TO = :partyId 
        AND H.FROM_DATE > CURRENT_TIMESTAMP 
        ORDER BY H.FROM_DATE ASC
    """, nativeQuery = true)
    List<Object[]> findUpcomingAppointments(@Param("partyId") String partyId);
    
//    @Query(value = """
//        SELECT PA.CONTACT_MECH_ID, PA.ADDRESS1, PA.ADDRESS2, PA.CITY, 
//            PA.POSTAL_CODE, PA.COUNTRY_GEO_ID, PA.STATE_PROVINCE_GEO_ID, PA.NOTES 
//        FROM PARTY_CONTACT_MECH PCM 
//        JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID 
//        WHERE PCM.PARTY_ID = :partyId
//    """, nativeQuery = true)
//    List<Object[]> findAddressByPartyId(@Param("partyId") String partyId);
//
//    @Query(value = """
//        SELECT TN.COUNTRY_CODE, TN.MOBILE_NUMBER 
//        FROM PARTY_CONTACT_MECH PCM 
//        JOIN CONTACT_MECH CM ON PCM.CONTACT_MECH_ID = CM.CONTACT_MECH_ID 
//        JOIN TELECOM_NUMBER TN ON CM.CONTACT_MECH_ID = TN.CONTACT_MECH_ID 
//        WHERE CM.CONTACT_MECH_TYPE_ID = 'TELECOM_NUMBER' 
//        AND PCM.PARTY_ID = :partyId 
//        ORDER BY CM.CREATED_STAMP DESC LIMIT 1
//    """, nativeQuery = true)
//    List<Object[]> findLatestTelecomByPartyId(@Param("partyId") String partyId);

    @Query(value = """
        SELECT PAC.CONTACT_ID, PAC.PARTY_ID, PAC.FULL_NAME, PAC.PHONE, PAC.RELATIONSHIP 
        FROM PATIENT_ALTERNATE_CONTACT PAC 
        WHERE PAC.PARTY_ID = :partyId 
        ORDER BY PAC.CREATED_STAMP DESC LIMIT 1
    """, nativeQuery = true)
    List<Object[]> findLatestAlternateContactByPartyId(@Param("partyId") String partyId);
 
    @Query(value = """
		        SELECT 
		    CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS name,
		    P.PARTY_ID AS partyId,
		    P.PERSONAL_TITLE AS title,
		    (SELECT SPECIALTY_NAME
		     FROM PARTY_CUSTOM_SPECIALTY PCS 
		     WHERE PCS.PARTY_ID = CTM.CARE_TEAM_MEMBER_PARTY_ID
		     UNION ALL
		     SELECT SP.SPECIALTY_NAME
		     FROM PARTY_SPECIALTY PS 
		     JOIN SPECIALTY SP ON PS.SPECIALTY_ID = SP.SPECIALTY_ID 
		     WHERE PS.PARTY_ID = CTM.CARE_TEAM_MEMBER_PARTY_ID
		     ORDER BY SPECIALTY_NAME
		     LIMIT 1) AS specialtyName
		FROM CARE_TEAM_MEMBER CTM 
		JOIN PERSON P ON P.PARTY_ID = CTM.CARE_TEAM_MEMBER_PARTY_ID
		WHERE CTM.PATIENT_PARTY_ID = :patientPartyId 
		ORDER BY CTM.CARE_TEAM_MEMBER_ID ASC

    """, nativeQuery = true)
    List<CareTeamMemberDTO> findCareTeamMembersByPatientPartyId(@Param("patientPartyId") String patientPartyId);
    
    @Query(value = "SELECT CONCEPT_CODE, CONCEPT_NAME FROM RACE WHERE RE_TYPE_ID IN ('DECLINE', 'RACE')", nativeQuery = true)
    List<Object[]> findRaceConcepts();
    
    @Query(value = "SELECT R.CONCEPT_CODE, R.CONCEPT_NAME " +
            "FROM RACE R, RACE_ASSOC RA " +
            "WHERE R.CONCEPT_CODE = RA.RACE_CODE_TO " +
            "AND R.RE_TYPE_ID = 'SUBRACE' " +
            "AND RA.RACE_CODE IN (:raceCodes)", nativeQuery = true)
    List<Object[]> findSubRaces(@Param("raceCodes") List<String> raceCodes);
    
    @Query(value = "SELECT CONCEPT_CODE, DISPLAY_NAME FROM GENDER_SEXUAL " +
            "WHERE CODE_TYPE_ID = 'GENDER_IDENTITY'", nativeQuery = true)
    List<Object[]> findGenderIdentities();
    
    @Query(value = "SELECT CONCEPT_CODE, DISPLAY_NAME FROM GENDER_SEXUAL " +
            "WHERE CODE_TYPE_ID = 'SEXUAL_ORIENTATION'", nativeQuery = true)
    List<Object[]> findSexualOrientations();
    
    @Query(value = "SELECT CONCEPT_CODE, CONCEPT_NAME FROM RACE " +
            "WHERE RE_TYPE_ID IN ('DECLINE', 'ETHNICITY')", nativeQuery = true)
    List<Object[]> findRaceEthnicity();
        
        @Query(value = """
        	    SELECT 
        	        PG.GROUP_NAME,       
        	        PA.ADDRESS1,          
        	        PA.ADDRESS2,          
        	        PA.CITY,              
        	        PA.STATE_PROVINCE_GEO_ID, 
        	        PA.POSTAL_CODE,       
        	        UL.PRIMARY_PHONE,     
        	        UL.COUNTRY_CODE,      
        	        PA.COUNTRY_GEO_ID     
        	    FROM USER_LOGIN UL
        	    LEFT JOIN PARTY_GROUP PG ON UL.PARTY_ID = PG.PARTY_ID
        	    LEFT JOIN PARTY_CONTACT_MECH PCM ON UL.PARTY_ID = PCM.PARTY_ID
        	    LEFT JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID
        	    WHERE UL.PARTY_ID = :partyId
        	    LIMIT 1
        	""", nativeQuery = true)
        	List<Object[]> getOrganizationContactRaw(@Param("partyId") String partyId);
    
	@Query(value = """
		    SELECT 
		      CASE 
		        WHEN SNOMED_CT IS NULL AND RXNORM IS NULL THEN ALLERGEN
		        ELSE SHORT_DESCRIPTION
		      END AS ALLERGY
		    FROM HEALTH_CARE_ALLERGY
		    WHERE PARTY_ID = :partyId
		    ORDER BY CREATED_STAMP ASC
		    LIMIT 1
		    """, nativeQuery = true)
		String getFirstAllergy(@Param("partyId") String partyId);
	
	
	@Query(value = "SELECT * FROM (" +
	        "SELECT " +
	        "HCPE.DATA_RESOURCE_ID AS resourceId, " +
	        "HCPE.FILE_NAME AS fileName, " +
	        "DATE(HCPE.FROM_DATE) AS fromDate, " +
	        "'HCPE' AS repositoryCode, " +
	        "'physical' AS resourceType, " +
	        "HCPE.HEALTH_CARE_VISIT_ID AS visitId " +
	        "FROM HEALTH_CARE_PHYSICAL_EXAMINATION HCPE " +
	        "INNER JOIN HEALTH_CARE_VISIT HCV ON HCPE.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID " +
	        "WHERE HCPE.PARTY_ID = :partyId " +
	        "AND (:searchParam IS NULL OR (HCPE.FILE_NAME LIKE CONCAT('%', :searchParam, '%') OR DATE(HCPE.FROM_DATE) = :searchDate OR HCPE.HEALTH_CARE_VISIT_ID = :searchParam)) " +

	        "UNION ALL " +

	        "SELECT " +
	        "PIDR.DATA_RESOURCE_ID AS resourceId, " +
	        "PIDR.FILE_NAME AS fileName, " +
	        "DATE(PIDR.FROM_DATE) AS fromDate, " +
	        "'PIDR' AS repositoryCode, " +
	        "'attchFile' AS resourceType, " +
	        "PIDR.HEALTH_CARE_VISIT_ID AS visitId " +
	        "FROM HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE PIDR " +
	        "INNER JOIN HEALTH_CARE_VISIT HCV ON PIDR.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID " +
	        "WHERE PIDR.PARTY_ID = :partyId " +
	        "AND PIDR.REPORT_TYPE NOT LIKE 'weblink' " +
	        "AND (:searchParam IS NULL OR (PIDR.FILE_NAME LIKE CONCAT('%', :searchParam, '%') OR DATE(PIDR.FROM_DATE) = :searchDate OR PIDR.HEALTH_CARE_VISIT_ID = :searchParam)) " +

	        "UNION ALL " +

	        "SELECT " +
	        "H.HEALTH_CARE_LAB_DATA_RESOURCE_ID AS resourceId, " +
	        "H.FILE_NAME AS fileName, " +
	        "DATE(H.FROM_DATE) AS fromDate, " +
	        "'HLDR' AS repositoryCode, " +
	        "'lab' AS resourceType, " +
	        "HL.HEALTH_CARE_VISIT_ID AS visitId " +
	        "FROM HEALTH_CARE_LABORATORY HL " +
	        "JOIN HEALTH_CARE_LAB_DATA_RESOURCES H ON H.HEALTH_CARE_LABORATORY_ID = HL.HEALTH_CARE_LABORATORY_ID " +
	        "INNER JOIN HEALTH_CARE_VISIT HCV ON HL.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID " +
	        "WHERE HL.PARTY_ID = :partyId " +
	        "AND (:searchParam IS NULL OR (H.FILE_NAME LIKE CONCAT('%', :searchParam, '%') OR DATE(H.FROM_DATE) = :searchDate OR HL.HEALTH_CARE_VISIT_ID = :searchParam))" +
	        ") AS all_documents " +
	        "ORDER BY fromDate DESC",
	        countQuery = "SELECT COUNT(*) FROM (" +
	                "SELECT 1 FROM HEALTH_CARE_PHYSICAL_EXAMINATION HCPE " +
	                "INNER JOIN HEALTH_CARE_VISIT HCV ON HCPE.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID " +
	                "WHERE HCPE.PARTY_ID = :partyId " +
	                "AND (:searchParam IS NULL OR (HCPE.FILE_NAME LIKE CONCAT('%', :searchParam, '%') OR DATE(HCPE.FROM_DATE) = :searchDate OR HCPE.HEALTH_CARE_VISIT_ID = :searchParam)) " +

	                "UNION ALL " +

	                "SELECT 1 FROM HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE PIDR " +
	                "INNER JOIN HEALTH_CARE_VISIT HCV ON PIDR.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID " +
	                "WHERE PIDR.PARTY_ID = :partyId " +
	                "AND PIDR.REPORT_TYPE NOT LIKE 'weblink' " +
	                "AND (:searchParam IS NULL OR (PIDR.FILE_NAME LIKE CONCAT('%', :searchParam, '%') OR DATE(PIDR.FROM_DATE) = :searchDate OR PIDR.HEALTH_CARE_VISIT_ID = :searchParam)) " +

	                "UNION ALL " +

	                "SELECT 1 FROM HEALTH_CARE_LABORATORY HL " +
	                "JOIN HEALTH_CARE_LAB_DATA_RESOURCES H ON H.HEALTH_CARE_LABORATORY_ID = HL.HEALTH_CARE_LABORATORY_ID " +
	                "INNER JOIN HEALTH_CARE_VISIT HCV ON HL.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID " +
	                "WHERE HL.PARTY_ID = :partyId " +
	                "AND (:searchParam IS NULL OR (H.FILE_NAME LIKE CONCAT('%', :searchParam, '%') OR DATE(H.FROM_DATE) = :searchDate OR HL.HEALTH_CARE_VISIT_ID = :searchParam))" +
	                ") AS total_count",
	        nativeQuery = true)
	Page<HealthcareDocumentProjection> findDocumentsByPartyId(
	        @Param("partyId") String partyId,
	        @Param("searchParam") String searchParam,
	        @Param("searchDate") LocalDate searchDate,
	        Pageable pageable);
	

	@Query(value = """
	        SELECT 
	            PN.FIRST_NAME,
	            PN.LAST_NAME,
	            PN.GENDER,
	            PN.BIRTH_DATE,
	            PA.ADDRESS1,
	            PA.ADDRESS2,
	            PA.CITY,
	            PA.POSTAL_CODE,
	            PA.COUNTRY_GEO_ID,
	            PA.STATE_PROVINCE_GEO_ID
	        FROM 
	            PERSON PN
	        JOIN PARTY_CONTACT_MECH PCM ON PN.PARTY_ID = PCM.PARTY_ID
	        JOIN CONTACT_MECH CM ON CM.CONTACT_MECH_ID = PCM.CONTACT_MECH_ID
	        JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID 
	        WHERE CM.CONTACT_MECH_TYPE_ID = 'POSTAL_ADDRESS' AND PN.PARTY_ID = :partyId
	        LIMIT 1
	    """, nativeQuery = true)
	    List<Object[]> getRawPatientDemographics(@Param("partyId") String partyId);

	 
	@Query("SELECT pl.id.label FROM PartyLabel pl JOIN ModuleLabel ml ON pl.id.labelId = ml.id.labelId WHERE ml.id.moduleAssignId = :partyId AND ml.id.module = 'PERSON'")
	List<String> findLabelsByPartyId(@Param("partyId") String partyId);
	    
}