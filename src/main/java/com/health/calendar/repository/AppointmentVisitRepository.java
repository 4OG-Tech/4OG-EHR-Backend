package com.health.calendar.repository;


import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.calendar.dto.AppointmentVisitDTO;
import com.health.model.entity.HealthCareVisit;

@Repository
public interface AppointmentVisitRepository extends JpaRepository<HealthCareVisit, String> {

	
	@Query(value = """
		    SELECT 
		        hcvR.HEALTH_CARE_VISIT_ID AS id,
		        CONCAT(
		            COALESCE(NULLIF(d.PERSONAL_TITLE, ''), ''),
		            CASE 
		                WHEN d.PERSONAL_TITLE IS NOT NULL AND d.PERSONAL_TITLE != '' THEN '.' 
		                ELSE '' 
		            END,
		            CASE 
		                WHEN d.PERSONAL_TITLE IS NOT NULL AND d.PERSONAL_TITLE != '' THEN ' ' 
		                ELSE '' 
		            END,
		            d.FIRST_NAME, ' ', d.LAST_NAME
		        ) AS doctorName,
		        hcv.PARTY_ID AS patientId,
		        CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) AS patientName,
		        pr.STATUS_ID AS patientStatus,
		        hcvR.DESCRIPTION AS description,
		        DATE_FORMAT(hcvR.LAST_UPDATED_STAMP, '%Y-%m-%d') AS visitDate,
		        DATE_FORMAT(hcvR.LAST_UPDATED_STAMP, '%h:%i %p') AS visitTime
		    FROM HEALTH_CARE_VISIT_REASON hcvR
		    INNER JOIN HEALTH_CARE_VISIT hcv ON hcvR.HEALTH_CARE_VISIT_ID = hcv.HEALTH_CARE_VISIT_ID
		    LEFT JOIN PERSON d ON d.PARTY_ID = hcv.DOCTOR_PARTY_ID
		    LEFT JOIN PERSON p ON p.PARTY_ID = hcv.PARTY_ID
		    LEFT JOIN PARTY pr ON pr.PARTY_ID = hcv.PARTY_ID
		    WHERE EXISTS (
		        SELECT 1 
		        FROM PARTY_RELATIONSHIP prRel
		        WHERE prRel.PARTY_ID_FROM = :partIdFrom
		        AND prRel.PARTY_ID_TO = hcv.DOCTOR_PARTY_ID
		        AND prRel.ROLE_TYPE_ID_FROM IN ('HOSPITAL-OWNER', 'HOSPITAL')
		    )
		    AND (:patientSearch IS NULL OR hcv.PARTY_ID = :patientSearch)
            AND (:doctorSearch IS NULL OR hcv.DOCTOR_PARTY_ID = :doctorSearch)
		    AND (:startDate IS NULL OR DATE(hcvR.LAST_UPDATED_STAMP) >= :startDate)
		    AND (:endDate IS NULL OR DATE(hcvR.LAST_UPDATED_STAMP) <= :endDate)
		    AND hcvR.DESCRIPTION IS NOT NULL
		    ORDER BY hcvR.LAST_UPDATED_STAMP DESC
		    """, nativeQuery = true)
		Page<AppointmentVisitDTO> searchHealthCareVisits(
		    @Param("partIdFrom") String partIdFrom,
		    @Param("patientSearch") String patientSearch,
		    @Param("doctorSearch") String doctorSearch,
		    @Param("startDate") LocalDate startDate,
		    @Param("endDate") LocalDate endDate,
		    Pageable pageable
		);

}
