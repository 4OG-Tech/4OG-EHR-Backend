    package com.health.dashboard.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.dashboard.dto.AppointmentBookingTypeStats;
import com.health.dashboard.dto.AppointmentVisitStats;
import com.health.dashboard.dto.NotVisitedAppointmentStats;
import com.health.model.entity.Party;

@Repository
public interface DashboardRepository  extends JpaRepository<Party, String> {

    //Demographic Statistics - Records
    @Query(value = "SELECT COUNT(*) AS totalRecords FROM HEALTH_CARE_VISIT hcv " +
            "JOIN PARTY_RELATIONSHIP pr ON pr.PARTY_ID_TO = hcv.DOCTOR_PARTY_ID " +
            "WHERE pr.PARTY_ID_FROM = :partyId " +
            "AND (pr.ROLE_TYPE_ID_TO = 'DOCTOR' " +
            "OR pr.ROLE_TYPE_ID_TO = 'HOSPITAL-USER' " +
            "OR pr.ROLE_TYPE_ID_TO = 'HOSPITAL-OWNER' " +
            "OR pr.ROLE_TYPE_ID_TO = 'HOSPITAL' " +
            "OR pr.ROLE_TYPE_ID_TO = 'HOSPITAL-ADMIN' " +
            "OR pr.ROLE_TYPE_ID_TO = 'LAB-USER' " +
            "OR pr.ROLE_TYPE_ID_TO = 'PHARMACY-USER' " +
            "OR pr.ROLE_TYPE_ID_TO = 'FRONT-OFFICE-USER')", 
        nativeQuery = true)
    int countTotalRecords(@Param("partyId") String partyId);

     //Demographic Statistics - user 
    @Query(value = "SELECT COUNT(*)  "
            + "FROM PARTY_RELATIONSHIP "
            + "WHERE PARTY_ID_FROM = :hospitalId  "
            + "  AND ROLE_TYPE_ID_TO IN ("
            + "       'DOCTOR', 'HOSPITAL-USER', 'HOSPITAL-OWNER', 'HOSPITAL', "
            + "       'HOSPITAL-ADMIN', 'LAB-USER', 'PHARMACY-USER', 'FRONT-OFFICE-USER') "
            + "  AND PARTY_ID_TO IN ( "
            + "    SELECT PARTY_ID "
            + "    FROM PARTY "
            + "    WHERE STATUS_ID = 'PARTY_ACTIVATED' "
            + "       OR STATUS_ID = 'PARTY_PENDING' "  
            + "       OR STATUS_ID IS NULL "
            + ");", 
            nativeQuery = true)
    int countTotalDoctors(@Param("hospitalId") String PartyIdFrom);

    //Demographic Statistics - patient 
     @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP WHERE ROLE_TYPE_ID_TO ='PATIENT' AND PARTY_ID_FROM= :partyIdFrom", 
             nativeQuery = true)
     Integer countTotalPatients(@Param("partyIdFrom") String PartyIdFrom);
     
     
     //Pending Tasks - Total Appointments Today
     @Query(value = "SELECT COUNT(*) as totalAppointmentsToday " +
             "FROM HEALTH_CARE_CALENDAR " +
             "WHERE DATE(FROM_DATE) = CURDATE() " +
             "AND PARTY_ID = :partyId", 
     nativeQuery = true)
     int countTotalAppointmentsToday(@Param("partyId") String partyId);
     
     
     //Pending Tasks - Unread Messages
     @Query(value = "SELECT COUNT(*) FROM MESSAGE_PARTY "
                + "WHERE PARTY_ID_TO = :partyId "
                + "AND IS_READ = 'N' "
                + "AND IS_DELETED IS NULL", 
                nativeQuery = true)
        int countUnreadMessageCount(@Param("partyId") String partyId);
     
     //Upcoming Appointments booking name and time
     @Query(value = "SELECT P.FIRST_NAME, P.LAST_NAME, " +
             "       CASE WHEN DATE(HCC.FROM_DATE) = CURDATE() " +
             "            THEN TIME_FORMAT(HCC.FROM_DATE, '%h:%i %p') " +
             "            ELSE DATE_FORMAT(HCC.FROM_DATE, '%h:%i %p') END AS APPOINTMENT_TIME, " +//'%d-%b
             "       HCC.FROM_DATE " +
             "FROM HEALTH_CARE_CALENDAR HCC " +
             "JOIN PERSON P ON HCC.PARTY_ID_TO = P.PARTY_ID " +
             "JOIN HEALTH_CARE_VISIT_STATUS HCVS ON HCC.HEALTH_CARE_VISIT_ID = HCVS.HEALTH_CARE_VISIT_ID " +
             "WHERE HCC.FROM_DATE > NOW() " +
             "AND HCC.PARTY_ID = :partyId " +
             "AND HCVS.STATUS_ID != 'HC_VISIT_COMPLETED' " +
             "ORDER BY HCC.FROM_DATE " +
             "LIMIT 5", 
             nativeQuery = true)
        List<Map<String, Object>> listAppointmentsToday(@Param("partyId") String partyId);
     
     
     //Appointment Booking Statistics
     @Query(value = "SELECT " +
                "    COUNT(CASE WHEN TRIAGE = 'Emergency' THEN 1 END) AS emergencyCount, " +
                "    COUNT(CASE WHEN TRIAGE = 'Urgent' THEN 1 END) AS urgentCount, " +
                "    COUNT(CASE WHEN TRIAGE = 'Normal' THEN 1 END) AS normalCount, " +
                "    COUNT(CASE WHEN TRIAGE = 'Custom' THEN 1 END) AS customCount, " +
                "    COUNT(CASE WHEN TRIAGE = 'FollowUp' THEN 1 END) AS followUpCount, " +
                "    COUNT(CASE WHEN TRIAGE = 'Routine' THEN 1 END) AS routineCheckUpCount " +
                "FROM " +
                "    HEALTH_CARE_CALENDAR HCC " +
                "JOIN " +
                "    PARTY_RELATIONSHIP PR " +
                "ON " +
                "    HCC.PARTY_ID = PR.PARTY_ID_TO " +
                "WHERE " +
                "    (PR.PARTY_ID_TO = :partyId AND (PR.ROLE_TYPE_ID_TO = 'HOSPITAL-OWNER' OR PR.ROLE_TYPE_ID_TO = 'HOSPITAL-ADMIN' OR PR.ROLE_TYPE_ID_TO = 'DOCTOR' OR PR.ROLE_TYPE_ID_TO = 'HOSPITAL-USER')) " +
                "    AND PR.ROLE_TYPE_ID_TO != 'PATIENT'", 
                nativeQuery = true)
        AppointmentBookingTypeStats getAppointmentBookingTypes(@Param("partyId") String partyId);
     
     
     //Appointment Visit Statistics
     
     @Query(value = "WITH LastThreeMonths AS ( " +
                "    SELECT " +
                "        DATE_FORMAT(DATE_SUB(CURRENT_DATE, INTERVAL n MONTH), '%b') AS MONTH_NAME, " +
                "        EXTRACT(YEAR FROM DATE_SUB(CURRENT_DATE, INTERVAL n MONTH)) AS YEAR " +
                "    FROM ( " +
                "        SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 " +
                "    ) AS MONTHS " +
                "), " +
                "PartyIDs AS ( " +
                "    SELECT PARTY_ID_TO FROM PARTY_RELATIONSHIP PR " +
                "    WHERE PR.PARTY_ID_TO = :partyId " +
                "    AND PR.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-USER','HOSPITAL-OWNER','HOSPITAL-ADMIN') " +
                "    AND PR.ROLE_TYPE_ID_TO <> 'PATIENT' " +
                "), " +
                "VisitCounts AS ( " +
                "    SELECT " +
                "        DATE_FORMAT(HCV.FROM_DATE, '%b') AS MONTH_NAME, " +
                "        EXTRACT(YEAR FROM HCV.FROM_DATE) AS YEAR, " +
                "        HCV_STATUS.STATUS_ID, COUNT(*) AS COUNT " +
                "    FROM HEALTH_CARE_CALENDAR HCV " +
                "    JOIN HEALTH_CARE_VISIT_STATUS HCV_STATUS " +
                "    ON HCV.HEALTH_CARE_VISIT_ID = HCV_STATUS.HEALTH_CARE_VISIT_ID " +
                "    WHERE HCV.PARTY_ID IN (SELECT PARTY_ID_TO FROM PartyIDs) " +
                "    AND HCV_STATUS.STATUS_ID IN ('HC_VISIT_SCHEDULED', 'HC_VISIT_IN_PROGRESS', 'HC_VISIT_COMPLETED', 'HC_VISIT_SIGNED_IN') " +
                "    AND HCV.FROM_DATE >= DATE_SUB(CURRENT_DATE, INTERVAL 3 MONTH) " +
                "    GROUP BY MONTH_NAME, YEAR, HCV_STATUS.STATUS_ID " +
                "), " +
                "AggregatedVisitCounts AS ( " +
                "    SELECT MONTH_NAME, YEAR, " +
                "        SUM(CASE WHEN STATUS_ID = 'HC_VISIT_SCHEDULED' THEN COUNT ELSE 0 END) AS SCHEDULED_COUNT, " +
                "        SUM(CASE WHEN STATUS_ID IN ('HC_VISIT_SIGNED_IN','HC_VISIT_IN_PROGRESS', 'HC_VISIT_COMPLETED') THEN COUNT ELSE 0 END) AS IN_PROGRESS_COUNT " +
                "    FROM VisitCounts " +
                "    GROUP BY MONTH_NAME, YEAR " +
                ") " +
                "SELECT LTM.MONTH_NAME, " +
                "    COALESCE(AVC.SCHEDULED_COUNT, 0) AS SCHEDULED_COUNT, " +
                "    COALESCE(AVC.IN_PROGRESS_COUNT, 0) AS IN_PROGRESS_COUNT " +
                "FROM LastThreeMonths LTM " +
                "LEFT JOIN AggregatedVisitCounts AVC " +
                "ON LTM.MONTH_NAME = AVC.MONTH_NAME AND LTM.YEAR = AVC.YEAR " +
                "ORDER BY STR_TO_DATE(CONCAT(LTM.YEAR, ' ', LTM.MONTH_NAME), '%Y %b')",
                nativeQuery = true)
        List<AppointmentVisitStats> getAppointmentVisitStats(@Param("partyId") String partyId);
     
     
     // Appointment Booking visit type Statistics (online vs in-person)
     @Query(value = "SELECT  " +
                "    COUNT(CASE WHEN HCC.VISIT_TYPE = 'inPerson' THEN 1 END) AS inpersonCount, " +
                "    COUNT(CASE WHEN HCC.VISIT_TYPE = 'Online' THEN 1 END) AS onlineCount " +
                "FROM  " +
                "    HEALTH_CARE_CALENDAR HCC " +
                "JOIN  " +
                "    PARTY_RELATIONSHIP PR " +
                "ON  " +
                "    HCC.PARTY_ID = PR.PARTY_ID_TO " +
                "WHERE  " +
                "    (PR.PARTY_ID_TO = :partyId AND (PR.ROLE_TYPE_ID_TO = 'HOSPITAL-OWNER' OR PR.ROLE_TYPE_ID_TO = 'HOSPITAL-ADMIN' OR PR.ROLE_TYPE_ID_TO = 'DOCTOR' OR PR.ROLE_TYPE_ID_TO = 'HOSPITAL-USER')) " +
                "    AND PR.ROLE_TYPE_ID_TO != 'PATIENT'", 
                nativeQuery = true)
        Map<String, Long> getAppointmentBookingStatus(@Param("partyId") String partyId);
    
     
    @Query(value = """
            SELECT 
                R.ROLE,
                COUNT(P.PARTY_ID) AS USER_COUNT
            FROM (
                SELECT 'HOSPITAL-ADMIN' AS ROLE
                UNION SELECT 'DOCTOR'
                UNION SELECT 'HOSPITAL-USER'
                UNION SELECT 'FRONT-OFFICE-USER'
                UNION SELECT 'LAB-USER'
                UNION SELECT 'PHARMACY-USER'
            ) R
            LEFT JOIN PARTY_RELATIONSHIP PR ON PR.ROLE_TYPE_ID_TO = R.ROLE AND PR.PARTY_ID_FROM = :partyId
            LEFT JOIN PARTY P ON PR.PARTY_ID_TO = P.PARTY_ID AND P.STATUS_ID != 'PARTY_CANCELLED'
            GROUP BY R.ROLE
            ORDER BY R.ROLE
            """, nativeQuery = true)
    List<Map<String, Object>> listAccessPrivileges(@Param("partyId") String partyId);
        
        
        @Query(value = "WITH LastSixMonths AS ( " +
                "    SELECT " +
                "        DATE_FORMAT(DATE_SUB(CURRENT_DATE, INTERVAL N MONTH), '%b') AS MONTH_NAME, " +
                "        EXTRACT(YEAR FROM DATE_SUB(CURRENT_DATE, INTERVAL N MONTH)) AS YEAR " +
                "    FROM (" +
                "        SELECT 0 AS N " +
                "        UNION SELECT 1 " +
                "        UNION SELECT 2 " +
                "        UNION SELECT 3 " +
                "        UNION SELECT 4 " +
                "        UNION SELECT 5 " +
                "    ) AS MONTHS " +
                "), " +
                "PartyVisitCounts AS ( " +
                "    SELECT " +
                "        LEFT(DATE_FORMAT(PR.FROM_DATE, '%b'), 3) AS MONTH_NAME, " +
                "        EXTRACT(MONTH FROM PR.FROM_DATE) AS MONTH, " +
                "        EXTRACT(YEAR FROM PR.FROM_DATE) AS YEAR, " +
                "        COUNT(*) AS COUNT  " +
                "    FROM " +
                "        PARTY_RELATIONSHIP PR " +
                "    WHERE " +
                "        PR.PARTY_ID_FROM = :partyId " +
                "        AND PR.ROLE_TYPE_ID_TO = 'PATIENT' " +
                "        AND PR.FROM_DATE >= DATE_SUB(CURRENT_DATE, INTERVAL 6 MONTH) " +
                "    GROUP BY " +
                "        LEFT(DATE_FORMAT(PR.FROM_DATE, '%b'), 3), " +
                "        EXTRACT(MONTH FROM PR.FROM_DATE), " +
                "        EXTRACT(YEAR FROM PR.FROM_DATE) " +
                ") " +
                "SELECT " +
                "    LSM.MONTH_NAME, " +
                "    COALESCE(PVC.COUNT, 0) AS COUNT " +
                "FROM " +
                "    LastSixMonths LSM " +
                "LEFT JOIN " +
                "    PartyVisitCounts PVC " +
                "ON " +
                "    LSM.MONTH_NAME = PVC.MONTH_NAME " +
                "    AND LSM.YEAR = PVC.YEAR " +
                "ORDER BY " +
                "    STR_TO_DATE(CONCAT(LSM.YEAR, ' ', LSM.MONTH_NAME), '%Y %b');", 
                nativeQuery = true)
        List<Object[]> getPatientVisitCounts(@Param("partyId") String partyId);
        
        
        @Query(value = "WITH LastSixMonths AS ( " +
                "    SELECT  " +
                "        DATE_FORMAT(DATE_SUB(CURRENT_DATE, INTERVAL N MONTH), '%b') AS MONTH_NAME,  " +
                "        EXTRACT(YEAR FROM DATE_SUB(CURRENT_DATE, INTERVAL N MONTH)) AS YEAR  " +
                "    FROM ( " +
                "        SELECT 0 AS N  " +
                "        UNION SELECT 1  " +
                "        UNION SELECT 2  " +
                "        UNION SELECT 3  " +
                "        UNION SELECT 4  " +
                "        UNION SELECT 5 " +
                "    ) AS MONTHS " +
                "),  " +
                "HealthCareVisitCounts AS ( " +
                "    SELECT  " +
                "        LEFT(DATE_FORMAT(HCV.FROM_DATE, '%b'), 3) AS MONTH_NAME,  " +
                "        EXTRACT(MONTH FROM HCV.FROM_DATE) AS MONTH, " +
                "        EXTRACT(YEAR FROM HCV.FROM_DATE) AS YEAR,  " +
                "        COUNT(*) AS COUNT   " +
                "    FROM  " +
                "        HEALTH_CARE_VISIT HCV " +
                "    JOIN  " +
                "        HEALTH_CARE_VISIT_STATUS HCV_STATUS " +
                "    ON  " +
                "        HCV.HEALTH_CARE_VISIT_ID = HCV_STATUS.HEALTH_CARE_VISIT_ID " +
                "    WHERE  " +
                "        HCV.DOCTOR_PARTY_ID = :doctorPartyId " +
                "        AND HCV.FROM_DATE >= DATE_SUB(CURRENT_DATE, INTERVAL 6 MONTH) " +
                "        AND HCV.HEALTH_CARE_VISIT_ID NOT IN ( " +
                "            SELECT HCV_SUB.HEALTH_CARE_VISIT_ID " +
                "            FROM HEALTH_CARE_CALENDAR HCV_SUB " +
                "            JOIN HEALTH_CARE_VISIT_STATUS HCV_STATUS_SUB " +
                "            ON HCV_SUB.HEALTH_CARE_VISIT_ID = HCV_STATUS_SUB.HEALTH_CARE_VISIT_ID " +
                "            WHERE HCV_SUB.PARTY_ID = :partyId " +
                "        ) " +
                "    GROUP BY  " +
                "        LEFT(DATE_FORMAT(HCV.FROM_DATE, '%b'), 3), " +
                "        EXTRACT(MONTH FROM HCV.FROM_DATE), " +
                "        EXTRACT(YEAR FROM HCV.FROM_DATE) " +
                ") " +
                "SELECT  " +
                "    LSM.MONTH_NAME,  " +
                "    COALESCE(HCVC.COUNT, 0) AS COUNT  " +
                "FROM  " +
                "    LastSixMonths LSM  " +
                "LEFT JOIN  " +
                "    HealthCareVisitCounts HCVC  " +
                "ON  " +
                "    LSM.MONTH_NAME = HCVC.MONTH_NAME  " +
                "    AND LSM.YEAR = HCVC.YEAR  " +
                "ORDER BY  " +
                "    STR_TO_DATE(CONCAT(HCVC.YEAR, ' ', HCVC.MONTH), '%Y %b');", 
                nativeQuery = true)
        List<Object[]> getIncompleteEhrCounts(@Param("doctorPartyId") String doctorPartyId, @Param("partyId") String partyId);
        
        
        @Query(value = "WITH LastSixMonths AS ( " +
                "    SELECT  " +
                "        DATE_FORMAT(DATE_SUB(CURRENT_DATE, INTERVAL n MONTH), '%b') AS MONTH_NAME,  " +
                "        EXTRACT(YEAR FROM DATE_SUB(CURRENT_DATE, INTERVAL n MONTH)) AS YEAR  " +
                "    FROM ( " +
                "        SELECT 0 AS n  " +
                "        UNION SELECT 1  " +
                "        UNION SELECT 2  " +
                "        UNION SELECT 3  " +
                "        UNION SELECT 4  " +
                "        UNION SELECT 5 " +
                "    ) AS MONTHS " +
                "),  " +
                "PaymentSums AS ( " +
                "    SELECT  " +
                "        LEFT(DATE_FORMAT(P.EFFECTIVE_DATE, '%b'), 3) AS MONTH_NAME,  " +
                "        EXTRACT(MONTH FROM P.EFFECTIVE_DATE) AS MONTH, " +
                "        EXTRACT(YEAR FROM P.EFFECTIVE_DATE) AS YEAR,  " +
                "        ROUND(SUM(P.AMOUNT)) AS TOTAL_AMOUNT " +
                "    FROM  " +
                "        PAYMENT P " +
                "    JOIN ( " +
                "        SELECT PA.PAYMENT_ID " +
                "        FROM PAYMENT_APPLICATION PA " +
                "        JOIN INVOICE_ROLE IR ON PA.INVOICE_ID = IR.INVOICE_ID " +
                "        WHERE IR.PARTY_ID = :partyId " +
                "    ) SUBQUERY ON P.PAYMENT_ID = SUBQUERY.PAYMENT_ID " +
                "    LEFT JOIN PAYMENT_METHOD PM ON P.PAYMENT_METHOD_ID = PM.PAYMENT_METHOD_ID " +
                "    WHERE  " +
                "        ( " +
                "            P.PAYMENT_METHOD_TYPE_ID != 'stripe'  " +
                "            OR (P.PAYMENT_METHOD_TYPE_ID = 'stripe' AND P.PAYMENT_PAID = 'paid') " +
                "        ) " +
                "        AND P.EFFECTIVE_DATE >= DATE_SUB(CURRENT_DATE, INTERVAL 6 MONTH) " +
                "    GROUP BY  " +
                "        LEFT(DATE_FORMAT(P.EFFECTIVE_DATE, '%b'), 3), " +
                "        EXTRACT(MONTH FROM P.EFFECTIVE_DATE), " +
                "        EXTRACT(YEAR FROM P.EFFECTIVE_DATE) " +
                ") " +
                "SELECT  " +
                "    LSM.MONTH_NAME,  " +
                "    COALESCE(PS.TOTAL_AMOUNT, 0) AS TOTAL_AMOUNT  " +
                "FROM  " +
                "    LastSixMonths LSM  " +
                "LEFT JOIN  " +
                "    PaymentSums PS  " +
                "ON  " +
                "    LSM.MONTH_NAME = PS.MONTH_NAME  " +
                "    AND LSM.YEAR = PS.YEAR  " +
                "ORDER BY  " +
                "    STR_TO_DATE(CONCAT(LSM.YEAR, ' ', LSM.MONTH_NAME), '%Y %b');", 
                nativeQuery = true)
        List<Object[]> getRevenueByMonth(@Param("partyId") String partyId);                     
        
        @Query(value = "WITH PartyIds AS (  "
                + "    SELECT PARTY_ID_TO   "
                + "    FROM PARTY_RELATIONSHIP PR  "
                + "    WHERE "
                + "    (PR.PARTY_ID_TO = :partyId AND PR.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-USER','HOSPITAL-OWNER','HOSPITAL-ADMIN', 'HOSPITAL')) "
                + "      AND PR.ROLE_TYPE_ID_TO <> 'PATIENT' "
                + "),  "
                + "LastThreeMonths AS (  "
                + "    SELECT   "
                + "        DATE_FORMAT(DATE_SUB(NOW(), INTERVAL n MONTH), '%b') AS MONTH_NAME,  "
                + "        YEAR(DATE_SUB(NOW(), INTERVAL n MONTH)) AS YEAR  "
                + "    FROM (  "
                + "        SELECT 0 AS n   "
                + "        UNION SELECT 1   "
                + "        UNION SELECT 2  "
                + "    ) AS MONTHS  "
                + "),   "
                + "ScheduledButNotVisited AS (  "
                + "    SELECT   "
                + "        DATE_FORMAT(HCV.FROM_DATE, '%b') AS MONTH_NAME,   "
                + "        COUNT(*) AS COUNT   "
                + "    FROM   "
                + "        HEALTH_CARE_CALENDAR HCV   "
                + "    JOIN   "
                + "        HEALTH_CARE_VISIT_STATUS HCV_STATUS   "
                + "    ON   "
                + "        HCV.HEALTH_CARE_VISIT_ID = HCV_STATUS.HEALTH_CARE_VISIT_ID   "
                + "    WHERE   "
                + "        HCV.PARTY_ID IN (SELECT PARTY_ID_TO FROM PartyIds)  "
                + "        AND HCV_STATUS.STATUS_ID = 'HC_VISIT_SCHEDULED'   "
                + "        AND HCV.FROM_DATE < NOW()  "
                + "        AND HCV.FROM_DATE >= DATE_SUB(NOW(), INTERVAL 3 MONTH)  "
                + "        AND NOT EXISTS (  "
                + "            SELECT 1   "
                + "            FROM HEALTH_CARE_VISIT_STATUS HCVS2   "
                + "            WHERE HCVS2.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID   "
                + "            AND HCVS2.STATUS_ID IN ('HC_VISIT_IN_PROGRESS', 'HC_VISIT_COMPLETED')  "
                + "        )  "
                + "    GROUP BY   "
                + "        MONTH_NAME  "
                + ")  "
                + "SELECT   "
                + "    LTM.MONTH_NAME,   "
                + "    COALESCE(SBNV.COUNT, 0) AS NOT_VISITED_COUNT  "
                + "FROM   "
                + "    LastThreeMonths LTM  "
                + "LEFT JOIN   "
                + "    ScheduledButNotVisited SBNV   "
                + "ON   "
                + "    LTM.MONTH_NAME = SBNV.MONTH_NAME  "
                + "ORDER BY   "
                + "    STR_TO_DATE(CONCAT(LTM.YEAR, ' ', LTM.MONTH_NAME), '%Y %b')", 
                nativeQuery = true)
        List<NotVisitedAppointmentStats> getNotVisitedAppointmentStats(@Param("partyId") String partyId);
    
}
