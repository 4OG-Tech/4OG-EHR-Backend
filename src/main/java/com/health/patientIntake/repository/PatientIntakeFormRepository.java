package com.health.patientIntake.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.model.entity.HealthCarePatientIntakeRequest;
import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PartyRelationshipIdCK;

import jakarta.transaction.Transactional;

public interface PatientIntakeFormRepository extends JpaRepository<PartyRelationship, PartyRelationshipIdCK> {

		@Query(
		    value = """
		        SELECT DISTINCT
		            PR.PARTY_ID_TO, 
		            PR.PARTY_ID_FROM, 
		            PG.GROUP_NAME, 
		            PN.FIRST_NAME, 
		            PN.LAST_NAME, 
		            UL.PRIMARY_PHONE, 
		            PA.ADDRESS1, 
		            PA.ADDRESS2,
		            PA.CITY, 
		            PA.POSTAL_CODE,
		            PN.PERSONAL_TITLE
		        FROM PARTY_RELATIONSHIP PR 
		        JOIN PARTY PY ON PY.PARTY_ID = PR.PARTY_ID_TO 
		        JOIN PERSON PN ON PN.PARTY_ID = PR.PARTY_ID_TO 
		        JOIN USER_LOGIN UL ON UL.PARTY_ID = PR.PARTY_ID_TO 
		        JOIN PARTY_GROUP PG ON PG.PARTY_ID = PR.PARTY_ID_FROM 
		        JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PR.PARTY_ID_FROM 
		        JOIN PARTY_CONTACT_MECH PCM ON PR.PARTY_ID_FROM = PCM.PARTY_ID 
		        JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID 
		        LEFT JOIN PARTY_CUSTOM_SPECIALTY PCS ON PCS.PARTY_ID = PR.PARTY_ID_TO
		        WHERE PY.STATUS_ID = 'PARTY_ACTIVATED' 
		          AND PSP.SUBSCRIPTION_STATUS = 'active' 
		          AND PR.PARTY_ID_FROM NOT IN (3230936,3348214,3350644,3555535,3599780)   
		          AND PR.ROLE_TYPE_ID_TO IN ( 'DOCTOR','HOSPITAL-OWNER','HOSPITAL-ADMIN', 'HOSPITAL') 
		          AND (
		              CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) LIKE CONCAT('%', :searchData, '%')
		              OR EXISTS (
		                    SELECT 1
		                    FROM PARTY_SPECIALTY PS
		                    JOIN SPECIALTY S ON S.SPECIALTY_ID = PS.SPECIALTY_ID
		                    WHERE PS.PARTY_ID = PR.PARTY_ID_TO
		                      AND S.SPECIALTY_NAME LIKE CONCAT('%',:searchData, '%')
		                )
		              OR EXISTS (
		                    SELECT 1
		                    FROM PARTY_CUSTOM_SPECIALTY PCS2
		                    WHERE PCS2.PARTY_ID = PR.PARTY_ID_TO
		                      AND PCS2.SPECIALTY_NAME LIKE CONCAT('%', :searchData, '%')
		                )
		          )
		          AND (
		              PA.CITY LIKE CONCAT('%', :searchLocation, '%')
		              OR PA.POSTAL_CODE LIKE CONCAT('%', :searchLocation, '%')
		          )
		    """,
		    countQuery = """
		        SELECT COUNT(*) 
		        FROM PARTY_RELATIONSHIP PR 
		        JOIN PARTY PY ON PY.PARTY_ID = PR.PARTY_ID_TO 
		        JOIN PERSON PN ON PN.PARTY_ID = PR.PARTY_ID_TO 
		        JOIN USER_LOGIN UL ON UL.PARTY_ID = PR.PARTY_ID_TO 
		        JOIN PARTY_GROUP PG ON PG.PARTY_ID = PR.PARTY_ID_FROM 
		        JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PR.PARTY_ID_FROM 
		        JOIN PARTY_CONTACT_MECH PCM ON PR.PARTY_ID_FROM = PCM.PARTY_ID 
		        JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID 
		        LEFT JOIN PARTY_CUSTOM_SPECIALTY PCS ON PCS.PARTY_ID = PR.PARTY_ID_TO
		        WHERE PY.STATUS_ID = 'PARTY_ACTIVATED' 
		          AND PSP.SUBSCRIPTION_STATUS ='active' 
		          AND PR.PARTY_ID_FROM NOT IN (3230936,3348214,3350644,3555535,3599780)   
		          AND PR.ROLE_TYPE_ID_TO IN ( 'DOCTOR','HOSPITAL-OWNER','HOSPITAL-ADMIN', 'HOSPITAL')
		          AND (
		              CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) LIKE CONCAT('%', :searchData, '%')
		              OR EXISTS (
		                    SELECT 1
		                    FROM PARTY_SPECIALTY PS
		                    JOIN SPECIALTY S ON S.SPECIALTY_ID = PS.SPECIALTY_ID
		                    WHERE PS.PARTY_ID = PR.PARTY_ID_TO
		                      AND S.SPECIALTY_NAME LIKE CONCAT('%',:searchData, '%')
		                )
		              OR EXISTS (
		                    SELECT 1
		                    FROM PARTY_CUSTOM_SPECIALTY PCS2
		                    WHERE PCS2.PARTY_ID = PR.PARTY_ID_TO
		                      AND PCS2.SPECIALTY_NAME LIKE CONCAT('%', :searchData, '%')
		                )
		          )
		          AND (
		              PA.CITY LIKE CONCAT('%', :searchLocation, '%')
		              OR PA.POSTAL_CODE LIKE CONCAT('%', :searchLocation, '%')
		          )
		    """,
		    nativeQuery = true
		)
		Page<Object[]> searchHospital(@Param("searchData") String searchData,
		                              @Param("searchLocation") String searchLocation,
		                              Pageable pageable);


		    //AND PR.ROLE_TYPE_ID_TO IN ('HOSPITAL' OR 'HOSPITAL-OWNER')
		    
		    @Query(value = """
		            SELECT  
		                PR.PARTY_ID_FROM as partyIdFrom,
		                PR.PARTY_ID_TO as partyIdTo,
		                P.FIRST_NAME as firstName,
		                P.LAST_NAME as lastName,
		                CASE 
		        		      WHEN PR.ROLE_TYPE_ID_FROM = 'HOSPITAL-OWNER' THEN 'HOSPITAL-OWNER'
							  WHEN PR.PARTY_ID_FROM = PR.PARTY_ID_TO THEN 'HOSPITAL'
							  ELSE PR.ROLE_TYPE_ID_TO
		        		 END  as roleTypeIdTo
		            FROM PARTY_RELATIONSHIP PR
		            JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PR.PARTY_ID_FROM = PSP.PARTY_ID
		            JOIN PARTY PY ON PR.PARTY_ID_TO = PY.PARTY_ID
		            JOIN PERSON P ON PR.PARTY_ID_TO = P.PARTY_ID
		            WHERE 
		                PR.ROLE_TYPE_ID_TO IN ( 'DOCTOR','HOSPITAL-OWNER','HOSPITAL-ADMIN','HOSPITAL')
		                AND PSP.SUBSCRIPTION_STATUS IN ('active', 'trialing') 
		                AND PY.STATUS_ID = 'PARTY_ACTIVATED' 
		                AND PR.PARTY_ID_FROM = :partyIdFrom
		            ORDER BY PR.PARTY_ID_TO
		            """, nativeQuery = true)
		    List<Object[]> findDoctorsByHospital(@Param("partyIdFrom") String partyIdFrom);
		    
		    
		    


		    
}
