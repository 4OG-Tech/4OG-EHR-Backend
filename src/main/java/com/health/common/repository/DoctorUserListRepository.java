package com.health.common.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.common.dto.UserDropdownListDTO;
import com.health.model.entity.Person;

@Repository
public interface DoctorUserListRepository extends JpaRepository<Person, String> {

		@Query(value = """
		    SELECT 
			    P.PARTY_ID AS partyId, 
			    PR.ROLE_TYPE_ID_TO AS roleTypeId,
			    P.FIRST_NAME AS firstName, 
			    P.MIDDLE_NAME AS middleName, 
			    P.LAST_NAME AS lastName,
			    COALESCE(
			        CASE 
			            WHEN PR.ROLE_TYPE_ID_TO IN ('PHARMACY-USER', 'LAB-USER') THEN AUL.USER_LOGIN_ID
			            ELSE UL.USER_LOGIN_ID 
			        END, ''
			    ) AS userLoginId,
			    UL.PRIMARY_PHONE AS primaryPhone, 
			    UL.COUNTRY_CODE AS countryCode,
			    UL.MOBILE_COUNTRY_CODE AS mobileCountry,
			    UL.MOBILE_NUMBER AS mobileNumber,
			    COALESCE(P.PERSONAL_TITLE, '') AS personalTitle
			    -- PPV.TIMESTAMP AS lastVisitedTimestamp
			FROM 
			    PERSON P
			INNER JOIN 
			    USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
			LEFT JOIN 
			    AUXILIARY_USER_LOGIN AUL ON P.PARTY_ID = AUL.PARTY_ID
			INNER JOIN 
			    PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
			INNER JOIN 
			    PARTY PY ON P.PARTY_ID = PY.PARTY_ID
			-- LEFT JOIN PARTY_PROFILE_VISITED PPV ON P.PARTY_ID = PPV.VISITED_PARTY_ID
			LEFT JOIN (
            SELECT PCM.PARTY_ID, TN.CONTACT_NUMBER
            FROM PARTY_CONTACT_MECH PCM
            JOIN TELECOM_NUMBER TN 
              ON PCM.CONTACT_MECH_ID = TN.CONTACT_MECH_ID
            ) TEL 
              ON TEL.PARTY_ID = P.PARTY_ID
			WHERE 
			    PR.ROLE_TYPE_ID_FROM IN ('HOSPITAL-OWNER', 'HOSPITAL')
			    AND PY.STATUS_ID = 'PARTY_ACTIVATED'
			    AND (:allowedRoles IS NULL OR FIND_IN_SET(PR.ROLE_TYPE_ID_TO, :allowedRoles))
			    AND (
			        (:isSelf = FALSE AND PR.PARTY_ID_FROM IN (:partyIdFromList))
			        OR (:isSelf = TRUE AND P.PARTY_ID = :loginUserId)
			    )
			    AND (:isExclude = FALSE OR P.PARTY_ID != :loginUserId)
			    AND (
			        :searchTerm IS NULL OR :searchTerm = '' OR (
			            REPLACE(CONCAT(P.FIRST_NAME, P.LAST_NAME), ' ', '') LIKE CONCAT('%', :searchTerm, '%')
					    OR TRIM(REPLACE(TEL.CONTACT_NUMBER, ' ', '')) LIKE TRIM(REPLACE(CONCAT('%', :searchTerm, '%'), ' ', ''))
			            OR TRIM(REPLACE(UL.PRIMARY_PHONE, ' ', '')) LIKE TRIM(REPLACE(CONCAT('%', :searchTerm, '%'), ' ', ''))
				        OR TRIM(REPLACE(UL.MOBILE_NUMBER, ' ', '')) LIKE TRIM(REPLACE(CONCAT('%', :searchTerm, '%'), ' ', ''))
			            OR P.PARTY_ID LIKE CONCAT(:searchTerm, '%') 
			            OR COALESCE(
			                CASE 
			                    WHEN PR.ROLE_TYPE_ID_TO IN ('PHARMACY-USER', 'LAB-USER') THEN AUL.USER_LOGIN_ID
			                    ELSE UL.USER_LOGIN_ID
			                END, ''
			            ) LIKE CONCAT('%', :searchTerm, '%')
			        )
			    )
			ORDER BY 
			    PY.LAST_UPDATED_STAMP DESC
			LIMIT 10;
		""", nativeQuery = true)
		List<Object[]> getUserDropdownList(
		        @Param("partyIdFromList") List<String> partyIdFromList,
		        @Param("searchTerm") String searchTerm,
		        @Param("isSelf") Boolean isSelf,
		        @Param("allowedRoles") String allowedRoles,
		        @Param("isExclude") boolean isExclude,
		        @Param("loginUserId") String loginUserId);

	
	   @Query(value = """
		        SELECT 
		            P.PARTY_ID AS partyId, 
		            'PATIENT' AS roleTypeId,
		            P.FIRST_NAME AS firstName, 
		            P.MIDDLE_NAME AS middleName, 
		            P.LAST_NAME AS lastName,
		            UL.USER_LOGIN_ID AS userLoginId, 
		            UL.PRIMARY_PHONE AS primaryPhone, 
		            UL.COUNTRY_CODE AS countryCode,
		            UL.MOBILE_COUNTRY_CODE AS mobileCountry,
		            UL.MOBILE_NUMBER AS mobileNumber,
		            COALESCE(P.PERSONAL_TITLE, '') AS personalTitle
		        FROM PERSON P
		        JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
		        JOIN PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
		        JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
		        WHERE PR.ROLE_TYPE_ID_TO = 'PATIENT'
		        AND PY.STATUS_ID = 'PARTY_ACTIVATED'
		        AND (
		            (PR.PARTY_ID_FROM = :partyIdFrom)
		            OR
		            (PR.PARTY_ID_FROM IN (
		                SELECT pr2.PARTY_ID_TO 
		                FROM PARTY_RELATIONSHIP pr2 
		                WHERE pr2.PARTY_ID_FROM = :partyIdFrom
		                AND pr2.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER')
		            ))
		        )
		        AND (PR.THRU_DATE IS NULL OR PR.THRU_DATE > CURRENT_TIMESTAMP())
		        AND (:searchTerm IS NULL OR :searchTerm = '' 
		            OR CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :searchTerm, '%') 
		            OR REPLACE(CONCAT(P.FIRST_NAME, P.LAST_NAME), ' ', '') LIKE CONCAT('%', :searchTerm, '%') 
		            OR REPLACE(CONCAT(COALESCE(P.PERSONAL_TITLE, ''), P.FIRST_NAME), ' ', '') LIKE CONCAT('%', :searchTerm, '%')
		            OR REPLACE(CONCAT(COALESCE(P.PERSONAL_TITLE, ''), P.FIRST_NAME, P.LAST_NAME), ' ', '') LIKE CONCAT('%', :searchTerm, '%')
		            OR P.PERSONAL_TITLE LIKE CONCAT('%', :searchTerm, '%')
		            OR UL.PRIMARY_PHONE LIKE CONCAT(:searchTerm, '%') 
		            OR UL.MOBILE_NUMBER LIKE CONCAT(:searchTerm, '%') 
		            OR P.PARTY_ID LIKE CONCAT(:searchTerm, '%') 
		            OR UL.USER_LOGIN_ID LIKE CONCAT('%', :searchTerm, '%'))
		        GROUP BY P.PARTY_ID, UL.USER_LOGIN_ID, UL.PRIMARY_PHONE, UL.MOBILE_NUMBER, PY.STATUS_ID,
		                 P.FIRST_NAME, P.MIDDLE_NAME, P.PERSONAL_TITLE, P.LAST_NAME
		        ORDER BY P.LAST_NAME
		        LIMIT 10
		    """, nativeQuery = true)
		    List<Object[]> getPatientDropdownList(
		        @Param("partyIdFrom") String partyIdFrom,
		        @Param("searchTerm") String searchTerm
		    );
		    
		    
		
		    
		    
	}









