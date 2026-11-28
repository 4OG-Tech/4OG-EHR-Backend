package com.health.admin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Party;

@Repository
public interface AdminEhrModuleUsageRepository extends JpaRepository<Party, String> {

    /**
     * Main query: filtered module usage counts (totalUsage + coding breakdowns).
     * favs/past columns are 0 here — they are filled by the separate global counts query.
     */
    @Query(value = """
            SELECT 'Problems' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.ICD10_CM_ID IS NULL OR HCD.ICD10_CM_ID='') AND (HCD.SNOMED_CT IS NULL OR HCD.SNOMED_CT='') AND (HCD.SHORT_DESCRIPTION IS NOT NULL AND HCD.SHORT_DESCRIPTION!='') THEN 1 ELSE 0 END) AS unCoded,
                SUM(CASE WHEN HCD.ICD10_CM_ID IS NOT NULL AND HCD.ICD10_CM_ID!='' THEN 1 ELSE 0 END) AS icd10,
                0 AS cvx,
                SUM(CASE WHEN HCD.SNOMED_CT IS NOT NULL AND HCD.SNOMED_CT!='' THEN 1 ELSE 0 END) AS snomed,
                0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_DIAGNOSIS HCD
            JOIN HEALTH_CARE_VISIT_REASON HCR ON HCD.HEALTH_CARE_DIAGNOSIS_ID = HCR.HEALTH_CARE_DIAGNOSIS_ID
            JOIN HEALTH_CARE_VISIT HCV ON HCR.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Medications' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.RXNORM IS NULL OR HCD.RXNORM='') AND (HCD.DRUG_CODE IS NULL OR HCD.DRUG_CODE='') AND HCD.SHORT_DESCRIPTION IS NOT NULL THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed,
                SUM(CASE WHEN HCD.RXNORM IS NOT NULL AND HCD.RXNORM!='' THEN 1 ELSE 0 END) AS rxnorm,
                0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs,
                SUM(CASE WHEN HCD.DRUG_CODE IS NOT NULL THEN 1 ELSE 0 END) AS hospCode
            FROM HEALTH_CARE_DRUG HCD
            LEFT JOIN HEALTH_CARE_DELIVERY HCDEL ON HCD.HEALTH_CARE_DELIVERY_ID = HCDEL.HEALTH_CARE_DELIVERY_ID
            LEFT JOIN HEALTH_CARE_VISIT HCV ON HCDEL.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            LEFT JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Procedures' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.ICD10_PCS_ID IS NULL OR HCD.ICD10_PCS_ID='') AND (HCD.CPT_ID IS NULL OR HCD.CPT_ID='') AND (HCD.HCPCS_ID IS NULL OR HCD.HCPCS_ID='') AND (HCD.SNOMED_CT IS NULL OR HCD.SNOMED_CT='') AND (HCD.PROCEDURE_CODE IS NULL OR HCD.PROCEDURE_CODE='') AND HCD.DESCRIPTION IS NOT NULL THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx,
                SUM(CASE WHEN HCD.SNOMED_CT IS NOT NULL AND HCD.SNOMED_CT!='' THEN 1 ELSE 0 END) AS snomed,
                0 AS rxnorm,
                SUM(CASE WHEN HCD.CPT_ID IS NOT NULL AND HCD.CPT_ID!='' THEN 1 ELSE 0 END) AS cpt,
                SUM(CASE WHEN HCD.HCPCS_ID IS NOT NULL AND HCD.HCPCS_ID!='' THEN 1 ELSE 0 END) AS hcpcs,
                0 AS loinc,
                SUM(CASE WHEN HCD.ICD10_PCS_ID IS NOT NULL AND HCD.ICD10_PCS_ID!='' THEN 1 ELSE 0 END) AS icd10Pcs,
                SUM(CASE WHEN HCD.PROCEDURE_CODE IS NOT NULL AND HCD.PROCEDURE_CODE!='' THEN 1 ELSE 0 END) AS hospCode
            FROM HEALTH_CARE_PROCEDURE HCD
            JOIN HEALTH_CARE_DELIVERY HCDEL ON HCD.HEALTH_CARE_DELIVERY_ID = HCDEL.HEALTH_CARE_DELIVERY_ID
            JOIN HEALTH_CARE_VISIT HCV ON HCDEL.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'TestOrder' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.LOINC_NUM IS NULL OR HCD.LOINC_NUM='') AND (HCD.TEST_CODE IS NULL OR HCD.TEST_CODE='') AND (HCD.SHORT_DESCRIPTION IS NOT NULL AND HCD.SHORT_DESCRIPTION!='') THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs,
                SUM(CASE WHEN HCD.LOINC_NUM IS NOT NULL AND HCD.LOINC_NUM!='' THEN 1 ELSE 0 END) AS loinc,
                0 AS icd10Pcs,
                SUM(CASE WHEN HCD.TEST_CODE IS NOT NULL AND HCD.TEST_CODE!='' THEN 1 ELSE 0 END) AS hospCode
            FROM HEALTH_CARE_LABORATORY HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE HCD.TEST_ORDER IS NULL
              AND (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Symptoms' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.ICD10_CM_ID IS NULL OR HCD.ICD10_CM_ID='') AND HCD.DESCRIPTION IS NOT NULL THEN 1 ELSE 0 END) AS unCoded,
                SUM(CASE WHEN HCD.ICD10_CM_ID IS NOT NULL AND HCD.ICD10_CM_ID!='' THEN 1 ELSE 0 END) AS icd10,
                0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_SYMPTOM HCD
            JOIN HEALTH_CARE_VISIT_REASON HCR ON HCD.HEALTH_CARE_SYMPTOM_ID = HCR.HEALTH_CARE_SYMPTOM_ID
            JOIN HEALTH_CARE_VISIT HCV ON HCR.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Visit Reason' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN HCD.DESCRIPTION IS NOT NULL AND HCD.DESCRIPTION!='' THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_VISIT_REASON HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE HCD.HEALTH_CARE_DIAGNOSIS_ID IS NULL AND HCD.HEALTH_CARE_SYMPTOM_ID IS NULL
              AND HCD.HEALTH_CARE_GOAL_ID IS NULL AND HCD.HEALTH_CARE_DEVICE_ID IS NULL
              AND (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Vitals' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.LOINC_NUM IS NULL OR HCD.LOINC_NUM='') AND (HCD.TEST_CODE IS NULL OR HCD.TEST_CODE='') AND HCD.SHORT_DESCRIPTION IS NOT NULL THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs,
                SUM(CASE WHEN HCD.LOINC_NUM IS NOT NULL AND HCD.LOINC_NUM!='' THEN 1 ELSE 0 END) AS loinc,
                0 AS icd10Pcs,
                SUM(CASE WHEN HCD.TEST_CODE IS NOT NULL AND HCD.TEST_CODE!='' THEN 1 ELSE 0 END) AS hospCode
            FROM HEALTH_CARE_LABORATORY HCD
            LEFT JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            LEFT JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE HCD.TEST_ORDER IN ('VITAL', 'MULTI_VITAL')
              AND (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Allergy' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.SNOMED_CT IS NULL OR HCD.SNOMED_CT='') AND (HCD.RXNORM IS NULL OR HCD.RXNORM='') AND (HCD.ALLERGEN IS NOT NULL OR (HCD.SHORT_DESCRIPTION IS NOT NULL AND HCD.SHORT_DESCRIPTION!='')) THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx,
                SUM(CASE WHEN HCD.SNOMED_CT IS NOT NULL AND HCD.SNOMED_CT!='' THEN 1 ELSE 0 END) AS snomed,
                SUM(CASE WHEN HCD.RXNORM IS NOT NULL AND HCD.RXNORM!='' THEN 1 ELSE 0 END) AS rxnorm,
                0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_ALLERGY HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Social History' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.SNOMED_CT IS NULL OR HCD.SNOMED_CT='') AND (HCD.DESCRIPTION IS NOT NULL AND HCD.DESCRIPTION!='') THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx,
                SUM(CASE WHEN HCD.SNOMED_CT IS NOT NULL AND HCD.SNOMED_CT!='' THEN 1 ELSE 0 END) AS snomed,
                0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_SOCIAL HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Family Health' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.ICD10_CM_ID IS NULL OR HCD.ICD10_CM_ID='') AND (HCD.SNOMED_CT IS NULL OR HCD.SNOMED_CT='') AND (HCD.SHORT_DESCRIPTION IS NOT NULL AND HCD.SHORT_DESCRIPTION!='') THEN 1 ELSE 0 END) AS unCoded,
                SUM(CASE WHEN HCD.ICD10_CM_ID IS NOT NULL AND HCD.ICD10_CM_ID!='' THEN 1 ELSE 0 END) AS icd10,
                0 AS cvx,
                SUM(CASE WHEN HCD.SNOMED_CT IS NOT NULL AND HCD.SNOMED_CT!='' THEN 1 ELSE 0 END) AS snomed,
                0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_FAMILY HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Delivery Note' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN HCD.DELIVERY_NOTES IS NOT NULL AND HCD.DELIVERY_NOTES!='' THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_DELIVERY HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (HCD.DELIVERY_NOTES IS NOT NULL AND HCD.DELIVERY_NOTES!='')
              AND (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Vaccine' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                SUM(CASE WHEN (HCD.CVX_CODE IS NULL OR HCD.CVX_CODE='') AND (HCD.VACCINE_NAME IS NOT NULL AND HCD.VACCINE_NAME!='') THEN 1 ELSE 0 END) AS unCoded,
                0 AS icd10,
                SUM(CASE WHEN HCD.CVX_CODE IS NOT NULL AND HCD.CVX_CODE!='' THEN 1 ELSE 0 END) AS cvx,
                0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_VACCINE HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'File Attachment' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past, 0 AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Referral' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past, 0 AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM PARTY_REFER HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Goals' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                0 AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_GOALS HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Directives' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                0 AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_DIRECTIVES HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Status' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past,
                0 AS unCoded,
                0 AS icd10, 0 AS cvx,
                SUM(CASE WHEN HCD.SNOMED_CT IS NOT NULL AND HCD.SNOMED_CT!='' THEN 1 ELSE 0 END) AS snomed,
                0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_STATUS HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Implantable Device' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past, 0 AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_IMPLANTABLE_DEVICES HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Amendment' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past, 0 AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_AMENDMENT HCD
            JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))

            UNION ALL

            SELECT 'Forms' AS module, COUNT(*) AS totalUsage,
                0 AS favs, 0 AS past, 0 AS unCoded,
                0 AS icd10, 0 AS cvx, 0 AS snomed, 0 AS rxnorm, 0 AS cpt, 0 AS hcpcs, 0 AS loinc, 0 AS icd10Pcs, 0 AS hospCode
            FROM HEALTH_CARE_CUSTOM_FORM_LIST_DATA HCD
            LEFT JOIN HEALTH_CARE_VISIT HCV ON HCD.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            LEFT JOIN USER_LOGIN PN ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            WHERE (:country IS NULL OR PN.MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR HCD.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR HCD.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            """,
            nativeQuery = true)
    List<Object[]> findEhrModuleUsage(
            @Param("country") String country,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate);

    /**
     * Separate query for global counts (favs/past) — these are unfiltered totals
     * that don't depend on country/date filters. Executed once and merged in Java.
     * Each row: [module, favs, past]
     */
    @Query(value = """
            SELECT 'Problems' AS module,
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DIAGNOSIS_ASSIGN), 0) AS favs,
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DIAGNOSIS WHERE THRU_DATE IS NOT NULL), 0) AS past
            UNION ALL
            SELECT 'Medications',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DRUG_ASSIGN), 0),
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DRUG WHERE THRU_DATE IS NOT NULL), 0)
            UNION ALL
            SELECT 'Procedures',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_PROCEDURE_ASSIGN), 0), 0
            UNION ALL
            SELECT 'TestOrder',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_LOINC_ASSIGN), 0), 0
            UNION ALL
            SELECT 'Symptoms',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_SYMPTOM_ASSIGN), 0),
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_SYMPTOM WHERE THRU_DATE IS NOT NULL), 0)
            UNION ALL
            SELECT 'Delivery Note',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DELIVERY_NOTE_ASSIGN), 0),
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DELIVERY WHERE THRU_DATE IS NOT NULL), 0)
            UNION ALL
            SELECT 'Vaccine',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_VACCINE_ASSIGN), 0), 0
            UNION ALL
            SELECT 'Goals',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_VACCINE_ASSIGN), 0),
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_GOALS WHERE THRU_DATE IS NOT NULL), 0)
            UNION ALL
            SELECT 'Directives',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DIRECTIVES_ASSIGN), 0),
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_DIRECTIVES WHERE THRU_DATE IS NOT NULL), 0)
            UNION ALL
            SELECT 'Status',
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_STATUS_ASSIGN), 0),
                COALESCE((SELECT COUNT(*) FROM HEALTH_CARE_STATUS WHERE THRU_DATE IS NOT NULL), 0)
            """,
            nativeQuery = true)
    List<Object[]> findEhrGlobalCounts();
}
