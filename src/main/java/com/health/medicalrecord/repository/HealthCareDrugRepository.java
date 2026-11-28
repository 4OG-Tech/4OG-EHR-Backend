package com.health.medicalrecord.repository;

import com.health.medicalrecord.dto.DrugRefillReminderDTO;
import com.health.medicalrecord.dto.MedicationAssignQueryDTO;
import com.health.medicalrecord.dto.MedicationQueryDTO;
import com.health.model.entity.HealthCareDrug;
import com.health.pharmacyorder.dto.HealthCareDrugDTO;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface HealthCareDrugRepository extends JpaRepository<HealthCareDrug, String> {

    @Query(value = """
                SELECT
                    d.HEALTH_CARE_DRUG_ID AS drugId,
                    h.HEALTH_CARE_VISIT_ID AS visitId,
                    h.HEALTH_CARE_DELIVERY_ID AS healthcareDeliveryId,
                    h.HEALTH_CARE_DRUG_ORDER_ID AS drugOrderId,
                    p.PARTY_ID AS patientPartyId,
                    d.RXNORM AS rxcui,
                    COALESCE(d.SHORT_DESCRIPTION, d.DRUG_NAME) AS drugName,
                    d.STRENGTH AS strength,
                    d.SIG_DIRECTIONS AS direction,
                    d.DISP_QUANTITY AS quantity,
                    d.REFILLS AS refills,
                    d.DAYS_SUPPLIED AS daySupply,
                    DATE_FORMAT(d.START_DATE, '%Y-%m-%d') AS startDate,
                    DATE_FORMAT(d.END_DATE, '%Y-%m-%d') AS endDate,
                    d.NOTES,
                    do.STATUS As status,
                    d.REFILLS_REMINDER_DATE_1 as refillsReminder1,
                    d.REFILLS_REMINDER_DATE_2 as refillsReminder2,
                    d.REFILLS_REMINDER_DATE_3 as refillsReminder3,
                    d.REFILLS_REMINDER_DATE_4 as refillsReminder4,
                    d.REFILLS_REMINDER_DATE_5 as refillsReminder5,
                    DATE_FORMAT(d.CREATED_STAMP, '%Y-%m-%d %H:%i:%s') AS createdStamp,
                    DATE_FORMAT(d.LAST_UPDATED_STAMP, '%Y-%m-%d %H:%i:%s') AS lastUpdatedStamp,
                    d.USER_FULLNAME as userFullName
                FROM HEALTH_CARE_DRUG d
                JOIN HEALTH_CARE_DELIVERY h ON d.HEALTH_CARE_DELIVERY_ID = h.HEALTH_CARE_DELIVERY_ID
                JOIN HEALTH_CARE_DRUG_ORDER do ON h.HEALTH_CARE_DRUG_ORDER_ID = do.HEALTH_CARE_DRUG_ORDER_ID
                JOIN PATIENT p ON h.PARTY_ID = p.PARTY_ID
                WHERE h.HEALTH_CARE_VISIT_ID = :visitId
            """, nativeQuery = true)
    List<MedicationQueryDTO> findMedicationDetailsByVisitId(@Param("visitId") String visitId);

    @Query(value = """
              SELECT
                  d.HEALTH_CARE_DRUG_ID as drugId,
                  h.HEALTH_CARE_VISIT_ID as visitId,
                  h.HEALTH_CARE_DELIVERY_ID as healthCareDeliveryId,
                  h.HEALTH_CARE_DRUG_ORDER_ID as drugOrderId,
                  h.PARTY_ID as partyId,
                  d.RXNORM as rxNorm,                
                  COALESCE(d.SHORT_DESCRIPTION, d.DRUG_NAME) AS shortDescription,
                  d.STRENGTH as strength,
                  d.SIG_DIRECTIONS as direction,
                  d.DISP_QUANTITY as quantity,
                  d.REFILLS as refills,
                  d.DAYS_SUPPLIED as daySupply,
                  DATE_FORMAT(d.START_DATE, '%Y-%m-%d') AS startDate,
                  DATE_FORMAT(d.END_DATE, '%Y-%m-%d') AS endDate,
                  d.NOTES as notes
              FROM HEALTH_CARE_DRUG d
              JOIN HEALTH_CARE_DELIVERY h ON d.HEALTH_CARE_DELIVERY_ID = h.HEALTH_CARE_DELIVERY_ID
              WHERE h.PARTY_ID = :patientPartyId
              AND (:visitId IS NULL OR h.HEALTH_CARE_VISIT_ID < :visitId)
              AND ((:type = 'Ended' AND d.THRU_DATE IS NOT NULL)
              OR (:type = 'Inprogress' AND d.THRU_DATE IS NULL))
              ORDER BY
              CASE
            WHEN :type = 'Inprogress' THEN d.HEALTH_CARE_DRUG_ID
            	ELSE d.THRU_DATE
            END DESC
              """, countQuery = """
            SELECT COUNT(*)
            FROM HEALTH_CARE_DRUG d
            JOIN HEALTH_CARE_DELIVERY h ON d.HEALTH_CARE_DELIVERY_ID = h.HEALTH_CARE_DELIVERY_ID
            WHERE h.PARTY_ID = :patientPartyId
              AND ((:type = 'Ended' AND d.THRU_DATE IS NOT NULL)
                OR (:type = 'Inprogress' AND d.THRU_DATE IS NULL))
            """, nativeQuery = true)
    Page<MedicationAssignQueryDTO> getPastMedications(@Param("patientPartyId") String patientPartyId,
            @Param("visitId") String visitId,
            @Param("type") String type, Pageable pageable);

    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCareDrug h WHERE h.healthCareDeliveryId = :deliveryId")
    void deleteByDeliveryId(@Param("deliveryId") String deliveryId);
    
    @Query("SELECT new com.health.pharmacyorder.dto.HealthCareDrugDTO(" +
            "d.rxNorm, d.shortDescription, d.sigDirections, d.strength, " +
            "d.healthCareDeliveryId, d.healthCareDrugId, d.dispQuantity, " +
            "d.daysSupplied, d.refills, d.notes, d.drugName) " +
            "FROM HealthCareDrug d WHERE d.healthCareDeliveryId = :deliveryId")
     List<HealthCareDrugDTO> findSelectedFieldsByDeliveryId(@Param("deliveryId") String deliveryId);
    
    @Query(value = """
            SELECT p.FIRST_NAME AS firstName, 
                   p.LAST_NAME AS lastName, 
                   hcd.HEALTH_CARE_DELIVERY_ID AS healthCareDeliveryId, 
                   hcd.HEALTH_CARE_VISIT_ID AS healthCareVisitId, 
                   hcd.PARTY_ID AS partyId, 
                   hcdg.REFILLS_REMINDER_DATE_1 AS reminderDate1, 
                   hcdg.REFILLS_REMINDER_DATE_2 AS reminderDate2, 
                   hcdg.REFILLS_REMINDER_DATE_3 AS reminderDate3, 
                   hcdg.REFILLS_REMINDER_DATE_4 AS reminderDate4, 
                   hcdg.REFILLS_REMINDER_DATE_5 AS reminderDate5
            FROM HEALTH_CARE_DRUG hcdg
            JOIN HEALTH_CARE_DELIVERY hcd ON hcdg.HEALTH_CARE_DELIVERY_ID = hcd.HEALTH_CARE_DELIVERY_ID
            JOIN PERSON p ON hcd.PARTY_ID = p.PARTY_ID
            WHERE hcdg.REFILLS_REMINDER_DATE_1 = CURDATE() + INTERVAL 1 DAY
               OR hcdg.REFILLS_REMINDER_DATE_2 = CURDATE() + INTERVAL 1 DAY
               OR hcdg.REFILLS_REMINDER_DATE_3 = CURDATE() + INTERVAL 1 DAY
               OR hcdg.REFILLS_REMINDER_DATE_4 = CURDATE() + INTERVAL 1 DAY
               OR hcdg.REFILLS_REMINDER_DATE_5 = CURDATE() + INTERVAL 1 DAY
            """, nativeQuery = true)
        List<DrugRefillReminderDTO> getDrugRefillReminders();

    @Query(value = """
            SELECT               
                COALESCE(d.SHORT_DESCRIPTION, d.DRUG_NAME) AS drugName,
                d.STRENGTH AS strength,
                d.SIG_DIRECTIONS AS direction,
                d.DISP_QUANTITY AS quantity
            FROM HEALTH_CARE_DRUG d
            JOIN HEALTH_CARE_DELIVERY h ON d.HEALTH_CARE_DELIVERY_ID = h.HEALTH_CARE_DELIVERY_ID
            JOIN HEALTH_CARE_DRUG_ORDER do ON h.HEALTH_CARE_DRUG_ORDER_ID = do.HEALTH_CARE_DRUG_ORDER_ID
            JOIN PATIENT p ON h.PARTY_ID = p.PARTY_ID
            WHERE h.HEALTH_CARE_VISIT_ID = :visitId
        """, nativeQuery = true)
        List<Object[]> findSimpleMedicationDetailsByVisitId(@Param("visitId") String visitId);

    List<HealthCareDrug> findAllByHealthCareDeliveryId(String healthCareDeliveryId);
}
