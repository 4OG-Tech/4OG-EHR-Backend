package com.health.dashboard.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.dashboard.dto.AppointmentQueueProjection;
import com.health.dashboard.dto.PatientAppointmentDashboardProjection;
import com.health.dashboard.dto.PatientBasicInfoProjection;
import com.health.dashboard.dto.PatientDashboardDiagnosisProjection;
import com.health.dashboard.dto.PatientDrugPrescriptionProjection;
import com.health.dashboard.dto.PatientHealthCareResultDTO;
import com.health.dashboard.dto.PatientInvoiceSummaryProjection;
import com.health.dashboard.dto.PatientLabTestProjection;
import com.health.dashboard.dto.PatientRecentVisitDashboardProjection;
import com.health.dashboard.dto.PatientVitalResultDTO;
import com.health.model.entity.Party;

@Repository
public interface PatientDashBoardRepository extends JpaRepository<Party, String> {
	
	
		//find the patient birth Date and blood Group 
	@Query("SELECT pr.firstName as firstName, pr.lastName as lastName, pr.personalTitle as personalTitle, pr.birthDate as birthDate, p.bloodGroupId as bloodGroupId " +
		       "FROM Person pr JOIN Patient p ON p.partyId = pr.partyId " +
		       "WHERE pr.partyId = :partyId")
		PatientBasicInfoProjection findPatientBasicInfo(@Param("partyId") String partyId);
		//last visit Id
		@Query(
		    value = "SELECT HEALTH_CARE_VISIT_ID FROM HEALTH_CARE_VISIT WHERE PARTY_ID = :partyId ORDER BY CREATED_STAMP DESC LIMIT 1",
		    nativeQuery = true
		)
		Optional<String> findLastHealthCareVisitIdByPartyId(@Param("partyId") String partyId);

		
		//height and weight 
		 @Query(value = """
			        SELECT DESCRIPTION, RESULT_UNIT, RESULT
			        FROM HEALTH_CARE_RESULTS
			        WHERE HEALTH_CARE_VISIT_ID = :visitId
			          AND PARTY_ID = :partyId
			          AND DESCRIPTION = :type
			        ORDER BY FROM_DATE DESC
			        LIMIT 1
			    """, nativeQuery = true)
			    Optional<PatientVitalResultDTO> findLatestByVisitIdAndPartyIdAndType(
			        @Param("visitId") String visitId,
			        @Param("partyId") String partyId,
			        @Param("type") String type
			    );
		 
		//BP
		@Query(value = """
		        SELECT 
		            DESCRIPTION, 
		            DATE_FORMAT(CREATED_STAMP, '%b %d %Y') AS CREATED_STAMP, 
		            RESULT 
		        FROM HEALTH_CARE_RESULTS 
		        WHERE PARTY_ID = :partyId 
		          AND DESCRIPTION = :type 
		        ORDER BY CREATED_STAMP ASC 
		        LIMIT 5
		    """, nativeQuery = true)
		    List<PatientHealthCareResultDTO> findLatestByPartyIdAndType(@Param("partyId") String partyId,@Param("type") String type);
		
	
		//upcoming appointment 
		@Query(value = """
		        SELECT 
		            CASE 
			            WHEN P.PERSONAL_TITLE IS NOT NULL AND P.PERSONAL_TITLE != '' 
			                THEN CONCAT(P.PERSONAL_TITLE, '. ', P.FIRST_NAME, ' ', P.LAST_NAME) 
			            ELSE CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) 
			        END AS providerName,
		            TIME(HCC.FROM_DATE) AS appointmentTime,
		            DATE(HCC.FROM_DATE) AS fromDate
		        FROM HEALTH_CARE_CALENDAR HCC
		        JOIN PERSON P ON HCC.PARTY_ID = P.PARTY_ID
		        JOIN HEALTH_CARE_VISIT_STATUS HCVS ON HCC.HEALTH_CARE_VISIT_ID = HCVS.HEALTH_CARE_VISIT_ID
		        WHERE HCC.FROM_DATE >= NOW()
		          AND HCC.PARTY_ID_TO = :partyIdTo
		        ORDER BY HCC.FROM_DATE
		        LIMIT 5
		        """, nativeQuery = true)
		    List<PatientAppointmentDashboardProjection> findUpcomingAppointmentsByPartyIdTo(@Param("partyIdTo") String partyIdTo);
		
			
		//your recent visit 
		@Query(value = """
		        SELECT 
		            hc.DESCRIPTION AS description,
		            CASE 
			            WHEN P.PERSONAL_TITLE IS NOT NULL AND P.PERSONAL_TITLE != '' 
			                THEN CONCAT(P.PERSONAL_TITLE, '. ', P.FIRST_NAME, ' ', P.LAST_NAME) 
			            ELSE CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) 
			        END AS providerName,
		            hcv.HEALTH_CARE_VISIT_ID AS healthCareVisitId,
		            hc.CREATED_STAMP AS createdStamp,
		            TIME(hc.CREATED_STAMP) AS visitTime,
		            DATE(hc.CREATED_STAMP) AS visitDate
		        FROM HEALTH_CARE_VISIT hcv
		        INNER JOIN HEALTH_CARE_VISIT_REASON hc ON hc.HEALTH_CARE_VISIT_ID = hcv.HEALTH_CARE_VISIT_ID
		        INNER JOIN PERSON P ON P.PARTY_ID = hcv.DOCTOR_PARTY_ID
		        WHERE hcv.PARTY_ID = :partyId
		        AND hc.DESCRIPTION IS NOT NULL
		        ORDER BY hc.CREATED_STAMP DESC
		        LIMIT 5
		        """, nativeQuery = true)
		  List<PatientRecentVisitDashboardProjection> findRecentVisitsByPartyId(@Param("partyId") String partyId);


		//problem module Data
		 @Query(value = """
			        SELECT 
			            hcd.HEALTH_CARE_DIAGNOSIS_ID AS healthCareDiagnosisId,
			            hcd.ICD10_CM_ID AS icd10CmId,
			            hcd.SNOMED_CT AS snomedCt,
			            hcd.PARTY_ID AS partyId,
			            hcd.DESCRIPTION AS description,
			            hcd.SHORT_DESCRIPTION AS shortDescription,
			            DATE(hcd.FROM_DATE) AS fromDate
			        FROM HEALTH_CARE_DIAGNOSIS hcd
			        JOIN HEALTH_CARE_VISIT_REASON hcvr 
			            ON hcd.HEALTH_CARE_DIAGNOSIS_ID = hcvr.HEALTH_CARE_DIAGNOSIS_ID
			        WHERE hcd.PARTY_ID = :partyId
			          AND hcvr.HEALTH_CARE_VISIT_ID = :visitId
			        ORDER BY hcd.LAST_UPDATED_STAMP DESC
			        LIMIT 1
	        """, nativeQuery = true)
	    Optional<PatientDashboardDiagnosisProjection> findLatestDiagnosisByPartyAndVisit(
	        @Param("partyId") String partyId,
	        @Param("visitId") String visitId
	    );
 
		 //Drug Data
		 @Query(value = """
	        SELECT 
	            hcd.HEALTH_CARE_DRUG_ID AS healthCareDrugId,
	            hcd.RXNORM AS rxnorm,
	            hcd.STRENGTH AS strength,
	            hcd.SHORT_DESCRIPTION AS shortDescription,
	            hcd.DRUG_NAME AS drugName,
	            hcd.DISP_QUANTITY AS dispQuantity,
	            hcd.SIG_DIRECTIONS AS sigDirections
	        FROM HEALTH_CARE_DRUG hcd
	        JOIN HEALTH_CARE_DELIVERY hcvr 
	            ON hcd.HEALTH_CARE_DELIVERY_ID = hcvr.HEALTH_CARE_DELIVERY_ID
	        WHERE hcvr.PARTY_ID = :partyId
	          AND hcvr.HEALTH_CARE_VISIT_ID = :visitId
	        ORDER BY hcd.LAST_UPDATED_STAMP DESC
	        LIMIT 1
	        """, nativeQuery = true)
	    Optional<PatientDrugPrescriptionProjection> findLatestDrugByPartyAndVisit(@Param("partyId") String partyId, @Param("visitId") String visitId);

 
		 //Test order data
		 @Query(value = """
	        SELECT 
	            IFNULL(l.LOINC_NUM, hcl.LOINC_NUM) AS loincNum,
	            IFNULL(l.LONG_COMMON_NAME, hcl.SHORT_DESCRIPTION) AS longCommonName,
	            hcl.SHORT_DESCRIPTION AS shortDescription
	        FROM HEALTH_CARE_LABORATORY hcl
	        LEFT JOIN LOINC l ON hcl.LOINC_NUM = l.LOINC_NUM
	        WHERE hcl.PARTY_ID = :partyId
	          AND hcl.HEALTH_CARE_VISIT_ID = :visitId
	          AND hcl.TEST_ORDER IS NULL
	        ORDER BY hcl.LAST_UPDATED_STAMP DESC
	        LIMIT 1
	        """, nativeQuery = true)
	    Optional<PatientLabTestProjection> findLatestLabTestByPartyAndVisit(
	        @Param("partyId") String partyId,
	        @Param("visitId") String visitId
	    );
		 
 
		 //invoice data 
		 @Query(value = """
	        SELECT
	            CASE 
		            WHEN P.PERSONAL_TITLE IS NOT NULL AND P.PERSONAL_TITLE != '' 
		                THEN CONCAT(P.PERSONAL_TITLE, '. ', P.FIRST_NAME, ' ', P.LAST_NAME) 
		            ELSE CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) 
		        END AS providerName,
	            I.PARTY_ID_FROM AS partyIdFrom,
	            I.INVOICE_ID AS invoiceId,
	            TIME(I.INVOICE_DATE) AS invoiceTime,
	            DATE(I.INVOICE_DATE) AS invoiceDate
	        FROM INVOICE I
	        JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
	        JOIN PARTY_GROUP PP ON PP.PARTY_ID = IR.PARTY_ID
	        LEFT JOIN PERSON P ON P.PARTY_ID = I.PARTY_ID_FROM
	        WHERE I.PARTY_ID = :partyId
	        ORDER BY I.INVOICE_ID DESC
	        LIMIT 5
	        """, nativeQuery = true)
	    List<PatientInvoiceSummaryProjection> findRecentInvoicesByPartyId(@Param("partyId") String partyId);
		

	 @Query(value = """
	         SELECT 
	             YOUR.CALENDAR_ID, 
	             YOUR.HEALTH_CARE_VISIT_ID, 
	             YOUR.PARTY_ID AS DOCTOR_ID, 
	             YOUR.PARTY_ID_TO AS PATIENT_ID, 
	             YOUR.TOKEN_NUMBER AS YOUR_TOKEN_NUMBER, 
	             YOUR.FROM_DATE AS YOUR_APPOINTMENT_TIME,
	             TIME(YOUR.FROM_DATE) AS APPOINTMENT_TIME, 
	             YOUR.QUEUE_STATUS AS YOUR_APPOINTMENT_STATUS, 
	             YOUR.LAST_UPDATED_STAMP AS YOUR_STATUS_DATE,
	             CURRENT.TOKEN_NUMBER AS CURRENT_TOKEN_NUMBER, 
	             CURRENT.QUEUE_STATUS AS CURRENT_APPOINTMENT_STATUS, 
	             CURRENT.LAST_UPDATED_STAMP AS CURRENT_STATUS_DATE
	         FROM (
	             SELECT 
	                 CALENDAR_ID, 
	                 HEALTH_CARE_VISIT_ID, 
	                 PARTY_ID,        
	                 PARTY_ID_TO,     
	                 TOKEN_NUMBER, 
	                 FROM_DATE, 
	                 QUEUE_STATUS, 
	                 LAST_UPDATED_STAMP
	             FROM HEALTH_CARE_CALENDAR
	             WHERE PARTY_ID_TO = :patientId
	               AND QUEUE_STATUS IN ('inProgress', 'waiting')
	               AND DATE(FROM_DATE) = CURDATE()
	             ORDER BY FROM_DATE
	             LIMIT 1
	         ) YOUR
	         LEFT JOIN (
	             SELECT 
	                 PARTY_ID,         
	                 TOKEN_NUMBER, 
	                 QUEUE_STATUS, 
	                 LAST_UPDATED_STAMP
	             FROM HEALTH_CARE_CALENDAR
	             WHERE QUEUE_STATUS = 'inProgress'
	              AND DATE(FROM_DATE) = CURDATE() 
	             ORDER BY LAST_UPDATED_STAMP DESC
	             LIMIT 1
	         ) CURRENT
	         ON YOUR.PARTY_ID = CURRENT.PARTY_ID
	         LIMIT 1
	         """, nativeQuery = true)
	     Optional<AppointmentQueueProjection> findTodayQueueStatus(@Param("patientId") String patientId);
}

